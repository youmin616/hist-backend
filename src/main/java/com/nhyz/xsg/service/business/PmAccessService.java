package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目访问边界：所有项目数据都以 pm_project_member 为准。
 * 系统管理员身份不自动获得项目权限；必须被加入项目，负责人身份也只对本项目生效。
 */
@Service
@RequiredArgsConstructor
public class PmAccessService {

    private final PmProjectMemberMapper memberMapper;
    private final PmTaskMapper taskMapper;

    /** 当前账号可访问的项目ID，不区分系统角色。 */
    public List<Long> visibleProjectIds() {
        return memberMapper.selectList(new LambdaQueryWrapper<PmProjectMember>()
                        .eq(PmProjectMember::getUserId, SecurityUtil.getUserId()))
                .stream().map(PmProjectMember::getProjectId).distinct().toList();
    }

    /** 非成员不能查看或参与项目。 */
    public void requireMember(Long projectId) {
        if (projectId == null || !isMember(projectId)) {
            throw new BizException(403, "你不是该项目成员，无权查看或参与该项目");
        }
    }

    public boolean isMember(Long projectId) {
        Long count = memberMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId)
                .eq(PmProjectMember::getUserId, SecurityUtil.getUserId()));
        return count != null && count > 0;
    }

    /** 项目负责人拥有本项目全部权限，其他成员按独立权限字段鉴权。 */
    public void requirePermission(Long projectId, String permission) {
        requireMember(projectId);
        List<PmProjectMember> members = memberMapper.selectList(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId)
                .eq(PmProjectMember::getUserId, SecurityUtil.getUserId()));
        boolean allowed = members.stream().anyMatch(m -> PmProjectMember.DUTY_DIRECTOR.equals(m.getDuty())
                || m.getPermission() != null && List.of(m.getPermission().split(",")).contains(permission));
        if (!allowed) {
            throw new BizException(403, "你没有该项目的" + permission + "权限");
        }
    }

    /** 只有项目负责人可以维护团队、修改项目或撤销其他负责人。 */
    public void requireDirector(Long projectId) {
        requireMember(projectId);
        Long count = memberMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId)
                .eq(PmProjectMember::getUserId, SecurityUtil.getUserId())
                .eq(PmProjectMember::getDuty, PmProjectMember.DUTY_DIRECTOR));
        if (count == null || count == 0) {
            throw new BizException(403, "仅本项目负责人可执行该操作");
        }
    }

    /** 通过任务反查项目并校验成员身份，防止跨项目访问日志或任务数据。 */
    public void requireTask(Long taskId) {
        PmTask task = taskId == null ? null : taskMapper.selectById(taskId);
        if (task == null) {
            throw new BizException("任务不存在");
        }
        requireMember(task.getProjectId());
    }
}
