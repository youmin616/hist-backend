package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.PmProject;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.vo.ProjectOverviewVO;
import com.nhyz.xsg.entity.vo.ProjectPageVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmOutlineDocMapper;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.mapper.PmWorkLogMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmBudgetItemService;
import com.nhyz.xsg.service.business.PmProjectService;
import com.nhyz.xsg.service.business.PmTaskService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 项目管理服务实现(多项目制)
 *
 * <p>各子模块数据(预算科目/归档文件/纲要/任务/日志)均按 project_id 隔离; taskService 用 @Lazy 注入打破与任务模块的循环依赖
 */
@Service
@RequiredArgsConstructor
public class PmProjectServiceImpl extends ServiceImpl<PmProjectMapper, PmProject>
        implements PmProjectService {

    private final PmBudgetItemService budgetItemService;
    @Lazy private final PmTaskService taskService;
    private final PmOutlineDocMapper outlineDocMapper;
    private final com.nhyz.xsg.mapper.PmTaskMapper taskMapper;
    private final com.nhyz.xsg.mapper.PmBudgetItemMapper budgetMapper;
    private final PmWorkLogMapper workLogMapper;
    private final PmProjectMemberMapper memberMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public PmProject current() {
        List<Long> visibleProjectIds = accessService.visibleProjectIds();
        if (visibleProjectIds.isEmpty()) {
            return null;
        }
        return baseMapper.selectFirstVisible(visibleProjectIds);
    }

    @Override
    public Page<ProjectPageVO> pageQuery(long current, long size, String name, String status) {
        List<Long> visibleProjectIds = accessService.visibleProjectIds();
        if (visibleProjectIds.isEmpty()) {
            Page<ProjectPageVO> empty = new Page<>(current, size, 0);
            empty.setRecords(List.of());
            return empty;
        }
        Page<PmProject> page =
                baseMapper.selectVisiblePage(
                        new Page<>(current, size), visibleProjectIds, name, status);
        List<PmProject> records = page.getRecords();
        List<Long> projectIds = records.stream().map(PmProject::getId).toList();

        // 任务统计: 按项目分组计数(总数/完成数), 批量查询避免 N+1
        Map<Long, Long> taskTotalMap = groupCount(PmTask.class);
        Map<Long, Long> taskDoneMap = new java.util.HashMap<>();
        if (!projectIds.isEmpty()) {
            for (Map<String, Object> row :
                    taskMapper.countGroupByProject(projectIds, PmTask.STATUS_DONE)) {
                taskDoneMap.put(
                        ((Number) row.get("pid")).longValue(),
                        ((Number) row.get("cnt")).longValue());
            }
        }

        // 预算已用合计: 按项目分组 SUM(used_amount)
        Map<Long, BigDecimal> usedMap = new java.util.HashMap<>();
        if (!projectIds.isEmpty()) {
            for (Map<String, Object> row : budgetMapper.sumUsedByProjectIds(projectIds)) {
                Object usedTotal = row.get("usedTotal");
                // 兼容旧部署未加引号的别名（usedtotal）及历史空汇总值。
                if (usedTotal == null) {
                    usedTotal = row.get("usedtotal");
                }
                usedMap.put(
                        ((Number) row.get("pid")).longValue(),
                        usedTotal == null ? BigDecimal.ZERO : new BigDecimal(usedTotal.toString()));
            }
        }

        Page<ProjectPageVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                p -> {
                                    ProjectPageVO vo = new ProjectPageVO();
                                    BeanUtils.copyProperties(p, vo);
                                    vo.setTaskTotal(taskTotalMap.getOrDefault(p.getId(), 0L));
                                    vo.setTaskDone(taskDoneMap.getOrDefault(p.getId(), 0L));
                                    vo.setBudgetUsedTotal(
                                            usedMap.getOrDefault(p.getId(), BigDecimal.ZERO));
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public PmProject detail(Long id) {
        PmProject project = getById(id);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        accessService.requireMember(id);
        return project;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void createProject(PmProject project) {
        if (!StringUtils.hasText(project.getName())) {
            throw new BizException("项目名称不能为空");
        }
        project.setId(null);
        if (!StringUtils.hasText(project.getStatus())) {
            project.setStatus(PmProject.STATUS_PLANNING);
        }
        save(project);
        // 创建者自动成为初始项目负责人，拥有全部项目权限。
        PmProjectMember creator = new PmProjectMember();
        creator.setProjectId(project.getId());
        creator.setUserId(SecurityUtil.getUserId());
        creator.setDuty(PmProjectMember.DUTY_DIRECTOR);
        creator.setPermission("BUDGET,OUTLINE,TASK,REVIEW");
        creator.setRemark("项目创建者、初始项目负责人");
        memberMapper.insert(creator);
    }

    @Override
    public void updateProject(PmProject project) {
        if (project.getId() == null) {
            throw new BizException("项目ID不能为空");
        }
        PmProject exist = getById(project.getId());
        if (exist == null) {
            throw new BizException("项目不存在");
        }
        accessService.requireDirector(exist.getId());
        updateById(project);
    }

    @Override
    public void deleteProject(Long id) {
        PmProject project = getById(id);
        if (project == null) {
            throw new BizException("项目不存在");
        }
        accessService.requireDirector(id);
        // 存在任何子数据(预算科目/任务/纲要/工作日志)时禁止删除, 防止产生孤儿数据
        Long budgetItems = budgetMapper.countByProjectId(id);
        if (budgetItems != null && budgetItems > 0) {
            throw new BizException("该项目下存在预算科目, 请先清理子数据后再删除");
        }
        Long tasks = taskMapper.countByProjectId(id);
        if (tasks != null && tasks > 0) {
            throw new BizException("该项目下存在任务, 请先清理子数据后再删除");
        }
        Long outlines = outlineDocMapper.countByProjectId(id);
        if (outlines != null && outlines > 0) {
            throw new BizException("该项目下存在纲要文档, 请先清理子数据后再删除");
        }
        List<Long> taskIds = taskMapper.selectIdsByProjectId(id);
        if (!taskIds.isEmpty()) {
            Long workLogs = workLogMapper.countByTaskIds(taskIds);
            if (workLogs != null && workLogs > 0) {
                throw new BizException("该项目下存在工作日志, 请先清理子数据后再删除");
            }
        }
        removeById(id);
    }

    @Override
    public ProjectOverviewVO overview() {
        ProjectOverviewVO vo = new ProjectOverviewVO();
        PmProject project = current();
        vo.setProject(project);
        // 项目未创建时返回全零统计, 避免前端空指针
        if (project == null) {
            vo.setBudget(null);
            vo.setTask(emptyTaskStats());
            return vo;
        }
        return buildOverview(project);
    }

    @Override
    public ProjectOverviewVO overview(Long id) {
        return buildOverview(detail(id));
    }

    @Override
    public void updateBudgetStatus(Long id, String status) {
        if (!List.of("SUBMITTED", "APPROVED", "EDITING").contains(status)) {
            throw new BizException("非法的预算审批状态: " + status);
        }
        PmProject project = detail(id);
        String required = "SUBMITTED".equals(status) ? "BUDGET" : "REVIEW";
        accessService.requirePermission(id, required);
        project.setBudgetStatus(status);
        updateById(project);
    }

    /** 构建指定项目的总览(预算统计+任务统计) */
    private ProjectOverviewVO buildOverview(PmProject project) {
        ProjectOverviewVO vo = new ProjectOverviewVO();
        vo.setProject(project);
        vo.setBudget(budgetItemService.stats(project.getId()));

        Long projectId = project.getId();
        long todo = taskMapper.countByProjectIdAndStatus(projectId, PmTask.STATUS_TODO);
        long doing = taskMapper.countByProjectIdAndStatus(projectId, PmTask.STATUS_IN_PROGRESS);
        long done = taskMapper.countByProjectIdAndStatus(projectId, PmTask.STATUS_DONE);
        long taskTotal = todo + doing + done;
        TaskWarningsVO warnings = taskService.warnings(projectId);

        ProjectOverviewVO.TaskStats taskStats = new ProjectOverviewVO.TaskStats();
        taskStats.setTotal(taskTotal);
        taskStats.setTodo(todo);
        taskStats.setInProgress(doing);
        taskStats.setDone(done);
        taskStats.setOverdue((long) warnings.getOverdue().size());
        taskStats.setDueSoon((long) warnings.getDueSoon().size());
        taskStats.setPercent(taskTotal == 0 ? 0 : (int) (done * 100 / taskTotal));
        vo.setTask(taskStats);
        return vo;
    }

    /** 全零任务统计(无项目时兜底) */
    private ProjectOverviewVO.TaskStats emptyTaskStats() {
        ProjectOverviewVO.TaskStats taskStats = new ProjectOverviewVO.TaskStats();
        taskStats.setTotal(0L);
        taskStats.setTodo(0L);
        taskStats.setInProgress(0L);
        taskStats.setDone(0L);
        taskStats.setOverdue(0L);
        taskStats.setDueSoon(0L);
        taskStats.setPercent(0);
        return taskStats;
    }

    /** 按项目分组统计任务总数(批量查询避免 N+1) */
    private Map<Long, Long> groupCount(Class<PmTask> clazz) {
        Map<Long, Long> map = new java.util.HashMap<>();
        for (Map<String, Object> row : taskMapper.countGroupByProject(null, null)) {
            map.put(((Number) row.get("pid")).longValue(), ((Number) row.get("cnt")).longValue());
        }
        return map;
    }
}
