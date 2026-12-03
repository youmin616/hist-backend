package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.po.PmWorkLog;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.PmWorkLogMapper;
import com.nhyz.xsg.service.business.PmTaskService;
import com.nhyz.xsg.entity.vo.TaskVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 项目任务督办服务实现
 * <p>进度与状态联动: 进度 100 自动置 DONE, 大于 0 自动转 IN_PROGRESS;
 * 删除任务时级联删除其工作日志; 预警按截止日期分"已逾期"与"3天内临期"两组</p>
 */
@Service
@RequiredArgsConstructor
public class PmTaskServiceImpl extends ServiceImpl<PmTaskMapper, PmTask> implements PmTaskService {

    private final PmWorkLogMapper workLogMapper;
    private final SysUserMapper sysUserMapper;
    private final com.nhyz.xsg.mapper.PmProjectMapper projectMapper;

    @Override
    public List<TaskVO> listAllProjects(Long projectId, String status, boolean onlyUnfinished) {
        // 跨项目任务汇总: 默认按截止日期升序, 逾期任务自然排在最前
        List<PmTask> tasks = list(new LambdaQueryWrapper<PmTask>()
                .eq(projectId != null, PmTask::getProjectId, projectId)
                .eq(StringUtils.hasText(status), PmTask::getStatus, status)
                .ne(onlyUnfinished, PmTask::getStatus, PmTask.STATUS_DONE)
                .orderByAsc(PmTask::getEndDate));
        List<TaskVO> result = toVOList(tasks);
        if (!result.isEmpty()) {
            Map<Long, String> projectNames = projectMapper.selectBatchIds(
                            result.stream().map(TaskVO::getProjectId).distinct().toList())
                    .stream().collect(Collectors.toMap(
                            com.nhyz.xsg.entity.po.PmProject::getId, com.nhyz.xsg.entity.po.PmProject::getName));
            result.forEach(vo -> vo.setProjectName(projectNames.get(vo.getProjectId())));
        }
        return result;
    }

    @Override
    public List<TaskVO> listTasks(Long projectId, String status, Long assigneeId) {
        List<PmTask> tasks = list(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId)
                .eq(StringUtils.hasText(status), PmTask::getStatus, status)
                .eq(assigneeId != null, PmTask::getAssigneeId, assigneeId)
                .orderByAsc(PmTask::getSort)
                .orderByAsc(PmTask::getCreateTime));
        return toVOList(tasks);
    }

    @Override
    public void createTask(PmTask task) {
        if (task.getProjectId() == null) {
            throw new BizException("项目ID不能为空");
        }
        if (!StringUtils.hasText(task.getTaskName())) {
            throw new BizException("任务名称不能为空");
        }
        task.setId(null);
        if (task.getProgress() == null) {
            task.setProgress(0);
        }
        if (!StringUtils.hasText(task.getStatus())) {
            task.setStatus(PmTask.STATUS_TODO);
        }
        if (task.getSort() == null) {
            task.setSort(0);
        }
        save(task);
    }

    @Override
    public void updateTask(PmTask task) {
        if (task.getId() == null) {
            throw new BizException("任务ID不能为空");
        }
        PmTask exist = getById(task.getId());
        if (exist == null) {
            throw new BizException("任务不存在");
        }
        updateById(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        PmTask task = getById(id);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        removeById(id);
        // 同时删除其下工作日志
        workLogMapper.delete(new LambdaQueryWrapper<PmWorkLog>().eq(PmWorkLog::getTaskId, id));
    }

    @Override
    public void updateProgress(Long id, Integer progress) {
        if (progress == null || progress < 0 || progress > 100) {
            throw new BizException("进度范围为0-100");
        }
        PmTask task = getById(id);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        task.setProgress(progress);
        // 进度驱动状态: 100 视为完成, 大于 0 视为进行中(0 保持原状态)
        if (progress == 100) {
            task.setStatus(PmTask.STATUS_DONE);
        } else if (progress > 0) {
            task.setStatus(PmTask.STATUS_IN_PROGRESS);
        }
        updateById(task);
    }

    @Override
    public TaskWarningsVO warnings(Long projectId) {
        LocalDate today = LocalDate.now();
        LocalDate soonEnd = today.plusDays(3);

        List<PmTask> unfinished = list(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId)
                .ne(PmTask::getStatus, PmTask.STATUS_DONE)
                .orderByAsc(PmTask::getEndDate));

        List<PmTask> overdue = unfinished.stream()
                .filter(t -> t.getEndDate() != null && t.getEndDate().isBefore(today))
                .toList();
        // 临期: 今天起 3 天内到期(含今天)
        List<PmTask> dueSoon = unfinished.stream()
                .filter(t -> t.getEndDate() != null
                        && !t.getEndDate().isBefore(today) && !t.getEndDate().isAfter(soonEnd))
                .toList();

        TaskWarningsVO vo = new TaskWarningsVO();
        vo.setOverdue(toVOList(overdue));
        vo.setDueSoon(toVOList(dueSoon));
        vo.setTodoCount(count(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId).eq(PmTask::getStatus, PmTask.STATUS_TODO)));
        vo.setDoingCount(count(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId).eq(PmTask::getStatus, PmTask.STATUS_IN_PROGRESS)));
        return vo;
    }

    private List<TaskVO> toVOList(List<PmTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return List.of();
        }
        List<Long> assigneeIds = tasks.stream().map(PmTask::getAssigneeId)
                .filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, SysUser> userMap = assigneeIds.isEmpty() ? Map.of()
                : sysUserMapper.selectBatchIds(assigneeIds).stream()
                        .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return tasks.stream().map(task -> {
            TaskVO vo = new TaskVO();
            BeanUtils.copyProperties(task, vo);
            SysUser assignee = task.getAssigneeId() == null ? null : userMap.get(task.getAssigneeId());
            vo.setAssigneeName(assignee != null ? assignee.getNickname() : null);
            return vo;
        }).toList();
    }
}
