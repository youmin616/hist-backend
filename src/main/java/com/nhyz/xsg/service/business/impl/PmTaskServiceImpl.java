package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.po.PmWorkLog;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.entity.po.SysUserSection;
import com.nhyz.xsg.entity.vo.TaskVO;
import com.nhyz.xsg.entity.vo.TaskWarningsVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmProjectMapper;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.PmWorkLogMapper;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.mapper.SysUserRoleMapper;
import com.nhyz.xsg.mapper.SysUserSectionMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.PmTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 项目任务服务。
 * 发布人负责创建任务、配置清单并查看进度；执行人只能勾选自己的清单项。
 * 进度始终由清单权重计算，发布人只能对未完成且确有需要时强制完成或删除。
 */
@Service
@RequiredArgsConstructor
public class PmTaskServiceImpl extends ServiceImpl<PmTaskMapper, PmTask> implements PmTaskService {

    private static final Long HISTORY_PROJECT_ID = 1L;

    private final PmWorkLogMapper workLogMapper;
    private final SysUserMapper sysUserMapper;
    private final PmProjectMapper projectMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final PmProjectMemberMapper memberMapper;
    private final SysUserSectionMapper userSectionMapper;
    private final ObjectMapper objectMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public List<TaskVO> listAllProjects(Long projectId, String status, boolean onlyUnfinished, boolean onlyMine) {
        // 跨项目任务也只允许来自当前账号已加入的项目。
        List<Long> visibleProjectIds = projectId == null ? accessService.visibleProjectIds() : List.of(projectId);
        if (projectId != null) {
            accessService.requireMember(projectId);
        }
        if (visibleProjectIds.isEmpty()) {
            return List.of();
        }
        Long uid = SecurityUtil.getUserId();
        List<PmTask> tasks = list(new LambdaQueryWrapper<PmTask>()
                .in(PmTask::getProjectId, visibleProjectIds)
                .eq(StringUtils.hasText(status), PmTask::getStatus, status)
                .ne(onlyUnfinished, PmTask::getStatus, PmTask.STATUS_DONE)
                .eq(PmTask::getAssigneeId, uid)
                .orderByAsc(PmTask::getEndDate));
        List<TaskVO> result = toVOList(tasks);
        fillProjectNames(result);
        return result;
    }

    @Override
    public List<TaskVO> listTasks(Long projectId, String status, Long assigneeId) {
        accessService.requireMember(projectId);
        Long uid = SecurityUtil.getUserId();
        // 项目任务页同时服务执行人与发布人，包括管理员也只能看到与本人相关的任务。
        List<PmTask> tasks = list(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId)
                .eq(StringUtils.hasText(status), PmTask::getStatus, status)
                .eq(assigneeId != null, PmTask::getAssigneeId, assigneeId)
                .and(w -> w.eq(PmTask::getAssigneeId, uid).or().eq(PmTask::getPublisherId, uid))
                .orderByAsc(PmTask::getSort)
                .orderByAsc(PmTask::getCreateTime));
        return toVOList(tasks);
    }

    @Override
    public List<TaskVO> listProjectGantt(Long projectId) {
        // 任务督办展示项目全局计划；仅项目负责人或 TASK 权限成员可读取全量任务。
        accessService.requirePermission(projectId, "TASK");
        List<PmTask> tasks = list(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId)
                .orderByAsc(PmTask::getStartDate)
                .orderByAsc(PmTask::getSort)
                .orderByAsc(PmTask::getId));
        List<TaskVO> result = toVOList(tasks);
        fillProjectNames(result);
        return result;
    }

    @Override
    public void createTask(PmTask task) {
        if (task.getProjectId() == null) {
            throw new BizException("项目ID不能为空");
        }
        accessService.requirePermission(task.getProjectId(), "TASK");
        if (!StringUtils.hasText(task.getTaskName())) {
            throw new BizException("任务名称不能为空");
        }
        if (task.getAssigneeId() == null || sysUserMapper.selectById(task.getAssigneeId()) == null) {
            throw new BizException("任务执行人不存在");
        }
        Long assigneeMember = memberMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, task.getProjectId())
                .eq(PmProjectMember::getUserId, task.getAssigneeId()));
        if (assigneeMember == null || assigneeMember == 0) {
            throw new BizException("任务执行人不是该项目成员，请先在项目团队中添加");
        }
        task.setId(null);
        task.setPublisherId(SecurityUtil.getUserId());
        task.setProgress(0);
        task.setStatus(PmTask.STATUS_TODO);
        if (task.getSort() == null) {
            task.setSort(0);
        }
        task.setChecklistJson(normalizeChecklist(task.getChecklistJson()));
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
        requirePublisher(exist);
        // 已开始的清单不可通过普通编辑覆盖完成状态，避免进度被意外重置。
        task.setChecklistJson(exist.getChecklistJson());
        task.setProgress(exist.getProgress());
        task.setStatus(exist.getStatus());
        task.setProjectId(exist.getProjectId());
        task.setPublisherId(exist.getPublisherId());
        updateById(task);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        PmTask task = getById(id);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        requirePublisher(task);
        if (PmTask.STATUS_DONE.equals(task.getStatus())) {
            throw new BizException("已完成任务不可删除");
        }
        removeById(id);
        workLogMapper.delete(new LambdaQueryWrapper<PmWorkLog>().eq(PmWorkLog::getTaskId, id));
    }

    @Override
    public void updateProgress(Long id, Integer progress) {
        PmTask task = getById(id);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        requirePublisher(task);
        if (!Objects.equals(progress, 100)) {
            throw new BizException("不能手动改写进度，请由执行人完成清单后自动计算");
        }
        if (PmTask.STATUS_DONE.equals(task.getStatus())) {
            return;
        }
        // 发布人强制完成只用于任务终止等特殊场景，并同步勾选所有清单项。
        markAllItemsDone(task);
        task.setProgress(100);
        task.setStatus(PmTask.STATUS_DONE);
        if (task.getStartedAt() == null) {
            task.setStartedAt(java.time.LocalDateTime.now());
        }
        if (task.getCompletedAt() == null) {
            task.setCompletedAt(java.time.LocalDateTime.now());
        }
        updateById(task);
    }

    @Override
    public TaskWarningsVO warnings(Long projectId) {
        accessService.requireMember(projectId);
        LocalDate today = LocalDate.now();
        LocalDate soonEnd = today.plusDays(3);
        Long uid = SecurityUtil.getUserId();
        List<PmTask> unfinished = list(new LambdaQueryWrapper<PmTask>()
                .eq(PmTask::getProjectId, projectId)
                .ne(PmTask::getStatus, PmTask.STATUS_DONE)
                .and(w -> w.eq(PmTask::getAssigneeId, uid)
                        .or().eq(PmTask::getPublisherId, uid))
                .orderByAsc(PmTask::getEndDate));
        List<PmTask> overdue = unfinished.stream()
                .filter(t -> t.getEndDate() != null && t.getEndDate().isBefore(today)).toList();
        List<PmTask> dueSoon = unfinished.stream()
                .filter(t -> t.getEndDate() != null && !t.getEndDate().isBefore(today)
                        && !t.getEndDate().isAfter(soonEnd)).toList();
        TaskWarningsVO vo = new TaskWarningsVO();
        vo.setOverdue(toVOList(overdue));
        vo.setDueSoon(toVOList(dueSoon));
        vo.setTodoCount(unfinished.stream().filter(t -> PmTask.STATUS_TODO.equals(t.getStatus())).count());
        vo.setDoingCount(unfinished.stream().filter(t -> PmTask.STATUS_IN_PROGRESS.equals(t.getStatus())).count());
        return vo;
    }

    @Override
    @Transactional
    public void completeItem(Long taskId, Integer index, Boolean done) {
        PmTask task = getById(taskId);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        accessService.requireTask(taskId);
        // 清单只能由执行人更新；即使发布人是管理员也不能代替执行人操作。
        if (!Objects.equals(task.getAssigneeId(), SecurityUtil.getUserId())) {
            throw new BizException(403, "只有任务执行人才能更新清单");
        }
        if (PmTask.STATUS_DONE.equals(task.getStatus())) {
            throw new BizException("任务已完成，清单不可再修改");
        }
        List<Map<String, Object>> items = readChecklist(task.getChecklistJson());
        if (index == null || index < 0 || index >= items.size()) {
            throw new BizException("清单项索引非法");
        }
        items.get(index).put("done", !Boolean.FALSE.equals(done));
        recalculateProgress(task, items);
        updateById(task);
    }

    @Override
    @Transactional
    public void startTask(Long taskId) {
        PmTask task = getById(taskId);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        accessService.requireTask(taskId);
        requireAssignee(task);
        if (PmTask.STATUS_DONE.equals(task.getStatus())) {
            throw new BizException("已完成任务不能重新开始");
        }
        if (task.getStartedAt() == null) {
            task.setStartedAt(java.time.LocalDateTime.now());
        }
        task.setStatus(PmTask.STATUS_IN_PROGRESS);
        updateById(task);
    }

    @Override
    @Transactional
    public void submitReport(Long taskId, Map<String, Object> body) {
        PmTask task = getById(taskId);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        accessService.requireTask(taskId);
        requireAssignee(task);
        String note = Objects.toString(body.get("note"), "").trim();
        String problem = Objects.toString(body.get("problem"), "").trim();
        Object evidenceValue = body.get("evidence");
        List<?> evidence = evidenceValue instanceof List<?> list ? list : List.of();
        if (!StringUtils.hasText(note) && !StringUtils.hasText(problem) && evidence.isEmpty()) {
            throw new BizException("请填写执行说明、问题反馈或上传执行凭证");
        }
        task.setExecutionNote(note);
        try {
            task.setEvidenceJson(objectMapper.writeValueAsString(evidence));
        } catch (Exception e) {
            throw new BizException("执行凭证格式不正确");
        }
        if (task.getStartedAt() == null) {
            task.setStartedAt(java.time.LocalDateTime.now());
        }
        if (!PmTask.STATUS_DONE.equals(task.getStatus())) {
            task.setStatus(PmTask.STATUS_IN_PROGRESS);
        }
        updateById(task);

        // 执行反馈同步形成本人工作日志，工作日志页面可以继续按任务查看。
        PmWorkLog workLog = new PmWorkLog();
        workLog.setTaskId(taskId);
        workLog.setUserId(SecurityUtil.getUserId());
        workLog.setContent(StringUtils.hasText(note) ? note : "上传执行凭证 " + evidence.size() + " 个");
        workLog.setProblem(problem);
        workLog.setResult("执行进度 " + (task.getProgress() == null ? 0 : task.getProgress()) + "%，凭证 "
                + evidence.size() + " 个");
        workLog.setLogDate(LocalDate.now());
        workLogMapper.insert(workLog);
    }

    /** 只有任务执行人能够开始任务、提交反馈或处理清单。 */
    private void requireAssignee(PmTask task) {
        if (!Objects.equals(task.getAssigneeId(), SecurityUtil.getUserId())) {
            throw new BizException(403, "只有任务执行人才能处理该任务");
        }
    }

    @Override
    @Transactional
    public void specialAssign(Map<String, Object> body) {
        Long projectId = numberValue(body.get("projectId"));
        if (!HISTORY_PROJECT_ID.equals(projectId)) {
            throw new BizException("专属任务分配仅支持校史馆项目");
        }
        accessService.requirePermission(projectId, "TASK");
        Long userId = numberValue(body.get("userId"));
        String kind = (String) body.get("kind");
        String taskName = (String) body.get("taskName");
        if (userId == null || kind == null || !StringUtils.hasText(taskName)) {
            throw new BizException("被分配人、任务类型与任务名称不能为空");
        }
        if (sysUserMapper.selectById(userId) == null) {
            throw new BizException("被分配用户不存在");
        }
        String sectionCode = (String) body.get("sectionCode");
        if ("SECTION_EDIT".equals(kind) && !StringUtils.hasText(sectionCode)) {
            throw new BizException("板块编辑任务必须指定负责板块");
        }
        Long membership = memberMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId).eq(PmProjectMember::getUserId, userId));
        if (membership == null || membership == 0) {
            throw new BizException("被分配人不是该项目成员，请先在项目团队中添加");
        }

        PmTask task = new PmTask();
        task.setProjectId(projectId);
        task.setTaskName(taskName);
        task.setAssigneeId(userId);
        task.setPublisherId(SecurityUtil.getUserId());
        task.setSectionCode(sectionCode);
        task.setAcceptStandard((String) body.get("acceptStandard"));
        task.setEndDate(body.get("endDate") == null ? null : LocalDate.parse(body.get("endDate").toString()));
        task.setStatus(PmTask.STATUS_TODO);
        task.setProgress(0);
        task.setSort(0);
        task.setChecklistJson(normalizeChecklist(null));
        save(task);

        String roleCode = switch (kind) {
            case "SECTION_EDIT" -> "SECTION_EDITOR";
            case "UPLOAD" -> "LIB_EDITOR";
            case "AUDIT" -> "INTERNAL_AUDITOR";
            default -> throw new BizException("非法专属任务类型: " + kind);
        };
        grantRole(userId, roleCode);
        if ("SECTION_EDIT".equals(kind)) {
            grantSection(userId, sectionCode);
        }
    }

    /** 规范化清单；未填写时生成一项占 100% 的主任务，兼容简单任务与每日清单。 */
    private String normalizeChecklist(String json) {
        try {
            List<Map<String, Object>> items = StringUtils.hasText(json)
                    ? objectMapper.readValue(json, new TypeReference<>() {}) : new ArrayList<>();
            if (items.isEmpty()) {
                Map<String, Object> main = new LinkedHashMap<>();
                main.put("name", "完成任务并提交成果");
                main.put("weight", 100);
                main.put("done", false);
                items.add(main);
            }
            double total = 0;
            for (Map<String, Object> item : items) {
                if (!StringUtils.hasText(Objects.toString(item.get("name"), ""))) {
                    throw new BizException("清单项名称不能为空");
                }
                double weight = Double.parseDouble(Objects.toString(item.getOrDefault("weight", 0), "0"));
                if (weight <= 0 || weight > 100) {
                    throw new BizException("清单权重必须大于0且不超过100");
                }
                total += weight;
                item.put("done", Boolean.TRUE.equals(item.get("done")));
            }
            if (Math.abs(total - 100) > 0.001) {
                throw new BizException("清单权重合计必须等于100%");
            }
            return objectMapper.writeValueAsString(items);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("任务清单格式不正确");
        }
    }

    private List<Map<String, Object>> readChecklist(String json) {
        try {
            if (!StringUtils.hasText(json)) {
                throw new BizException("该任务没有清单项");
            }
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("任务清单格式不正确");
        }
    }

    private void recalculateProgress(PmTask task, List<Map<String, Object>> items) {
        java.util.function.ToDoubleFunction<Map<String, Object>> weight = i ->
                Double.parseDouble(Objects.toString(i.getOrDefault("weight", 0), "0"));
        double totalWeight = items.stream().mapToDouble(weight).sum();
        double doneWeight = items.stream().filter(i -> Boolean.TRUE.equals(i.get("done")))
                .mapToDouble(weight).sum();
        int progress = totalWeight <= 0 ? 0 : (int) Math.round(doneWeight * 100 / totalWeight);
        try {
            task.setChecklistJson(objectMapper.writeValueAsString(items));
        } catch (Exception e) {
            throw new BizException("清单保存失败");
        }
        task.setProgress(progress);
        if (progress > 0 && task.getStartedAt() == null) {
            task.setStartedAt(java.time.LocalDateTime.now());
        }
        if (progress == 100 && task.getCompletedAt() == null) {
            task.setCompletedAt(java.time.LocalDateTime.now());
        }
        task.setStatus(progress == 100 ? PmTask.STATUS_DONE
                : progress > 0 ? PmTask.STATUS_IN_PROGRESS : PmTask.STATUS_TODO);
    }

    private void markAllItemsDone(PmTask task) {
        List<Map<String, Object>> items = readChecklist(task.getChecklistJson());
        items.forEach(i -> i.put("done", true));
        try {
            task.setChecklistJson(objectMapper.writeValueAsString(items));
        } catch (Exception e) {
            throw new BizException("清单保存失败");
        }
    }

    private void requirePublisher(PmTask task) {
        accessService.requireTask(task.getId());
        if (!Objects.equals(task.getPublisherId(), SecurityUtil.getUserId())) {
            throw new BizException(403, "只有任务发布人才能执行该操作");
        }
    }

    private void grantRole(Long userId, String roleCode) {
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, roleCode));
        if (role == null) {
            throw new BizException("系统角色未初始化: " + roleCode);
        }
        Long count = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId).eq(SysUserRole::getRoleId, role.getId()));
        if (count == null || count == 0) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(role.getId());
            userRoleMapper.insert(userRole);
        }
    }

    private void grantSection(Long userId, String sectionCode) {
        Long count = userSectionMapper.selectCount(new LambdaQueryWrapper<SysUserSection>()
                .eq(SysUserSection::getUserId, userId).eq(SysUserSection::getSectionCode, sectionCode));
        if (count == null || count == 0) {
            SysUserSection userSection = new SysUserSection();
            userSection.setUserId(userId);
            userSection.setSectionCode(sectionCode);
            userSectionMapper.insert(userSection);
        }
    }

    private Long numberValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void fillProjectNames(List<TaskVO> result) {
        if (result.isEmpty()) {
            return;
        }
        Map<Long, String> names = projectMapper.selectBatchIds(result.stream().map(TaskVO::getProjectId).distinct().toList())
                .stream().collect(Collectors.toMap(com.nhyz.xsg.entity.po.PmProject::getId,
                        com.nhyz.xsg.entity.po.PmProject::getName));
        result.forEach(vo -> vo.setProjectName(names.get(vo.getProjectId())));
    }

    private List<TaskVO> toVOList(List<PmTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = tasks.stream()
                .flatMap(t -> java.util.stream.Stream.of(t.getAssigneeId(), t.getPublisherId()))
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, SysUser> userMap = userIds.isEmpty() ? Map.of() : sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        return tasks.stream().map(task -> {
            TaskVO vo = new TaskVO();
            BeanUtils.copyProperties(task, vo);
            SysUser assignee = task.getAssigneeId() == null ? null : userMap.get(task.getAssigneeId());
            SysUser publisher = task.getPublisherId() == null ? null : userMap.get(task.getPublisherId());
            vo.setAssigneeName(assignee == null ? null : assignee.getNickname());
            vo.setPublisherName(publisher == null ? null : publisher.getNickname());
            return vo;
        }).toList();
    }
}
