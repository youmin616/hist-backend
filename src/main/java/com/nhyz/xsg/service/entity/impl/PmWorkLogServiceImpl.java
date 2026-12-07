package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.WorkLogSaveDTO;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.po.PmWorkLog;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.WorkLogVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.PmWorkLogMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.PmWorkLogService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 任务工作日志实现: 登记/删除日志, 查询时回填任务名称与用户昵称。 所有日志均限定在项目成员边界内，删除仅限本人。 */
@Service
@RequiredArgsConstructor
public class PmWorkLogServiceImpl extends ServiceImpl<PmWorkLogMapper, PmWorkLog>
        implements PmWorkLogService {

    private final PmTaskMapper taskMapper;
    private final SysUserMapper sysUserMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public Page<WorkLogVO> pageQuery(
            Long projectId, Long taskId, long current, long size, String scope) {
        accessService.requireMember(projectId);
        List<Long> scopedTaskIds;
        if (taskId != null) {
            PmTask selected = taskMapper.selectById(taskId);
            if (selected == null) {
                throw new BizException("任务不存在");
            }
            accessService.requireTask(taskId);
            if (!projectId.equals(selected.getProjectId())) {
                throw new BizException("任务不属于当前项目");
            }
            scopedTaskIds = List.of(taskId);
        } else {
            scopedTaskIds = taskMapper.selectIdsByProjectId(projectId);
        }
        if (scopedTaskIds.isEmpty()) {
            Page<WorkLogVO> empty = new Page<>(current, size, 0);
            empty.setRecords(List.of());
            return empty;
        }
        Page<PmWorkLog> page =
                baseMapper.selectPageByTaskIds(
                        new Page<>(current, size),
                        scopedTaskIds,
                        "mine".equals(scope) ? SecurityUtil.getUserId() : null);
        List<PmWorkLog> records = page.getRecords();

        // 批量查任务/用户再按 id 建索引回填, 避免逐条查询产生 N+1
        List<Long> taskIds =
                records.stream()
                        .map(PmWorkLog::getTaskId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, PmTask> taskMap =
                taskIds.isEmpty()
                        ? Map.of()
                        : taskMapper.selectBatchIds(taskIds).stream()
                                .collect(Collectors.toMap(PmTask::getId, Function.identity()));

        List<Long> userIds =
                records.stream()
                        .map(PmWorkLog::getUserId)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<Long, SysUser> userMap =
                userIds.isEmpty()
                        ? Map.of()
                        : sysUserMapper.selectBatchIds(userIds).stream()
                                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        Page<WorkLogVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                records.stream()
                        .map(
                                log -> {
                                    WorkLogVO vo = new WorkLogVO();
                                    BeanUtils.copyProperties(log, vo);
                                    PmTask task =
                                            log.getTaskId() == null
                                                    ? null
                                                    : taskMap.get(log.getTaskId());
                                    vo.setTaskName(task != null ? task.getTaskName() : null);
                                    SysUser user =
                                            log.getUserId() == null
                                                    ? null
                                                    : userMap.get(log.getUserId());
                                    vo.setUserName(user != null ? user.getNickname() : null);
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    @Override
    public void createWorkLog(WorkLogSaveDTO dto) {
        PmTask task = taskMapper.selectById(dto.getTaskId());
        if (task == null) {
            throw new BizException("任务不存在");
        }
        accessService.requireTask(task.getId());
        PmWorkLog workLog = new PmWorkLog();
        workLog.setTaskId(dto.getTaskId());
        workLog.setUserId(SecurityUtil.getUserId());
        workLog.setContent(dto.getContent());
        workLog.setProblem(dto.getProblem());
        workLog.setResult(dto.getResult());
        workLog.setLogDate(dto.getLogDate() != null ? dto.getLogDate() : java.time.LocalDate.now());
        save(workLog);
    }

    @Override
    public void deleteWorkLog(Long id) {
        PmWorkLog workLog = getById(id);
        if (workLog == null) {
            throw new BizException("工作日志不存在");
        }
        accessService.requireTask(workLog.getTaskId());
        Long currentUserId = SecurityUtil.getUserId();
        boolean isOwner = currentUserId != null && currentUserId.equals(workLog.getUserId());
        if (!isOwner) {
            throw new BizException(403, "仅本人可删除该日志");
        }
        removeById(id);
    }
}
