package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;
import com.nhyz.xsg.mapper.PmProjectMemberMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.service.entity.PmProjectMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 项目团队成员实现(岗位架构): 按项目维护成员岗位, 板块专项负责人需指定板块
 */
@Service
@RequiredArgsConstructor
public class PmProjectMemberServiceImpl extends ServiceImpl<PmProjectMemberMapper, PmProjectMember>
        implements PmProjectMemberService {

    /** 合法岗位编码。岗位只描述职责，功能权限单独保存在 permission 字段。 */
    private static final Set<String> DUTIES = Set.of(
            PmProjectMember.DUTY_DIRECTOR, PmProjectMember.DUTY_TECH,
            PmProjectMember.DUTY_PLAN, PmProjectMember.DUTY_DATA, PmProjectMember.DUTY_SECTION);
    private static final Set<String> PERMISSIONS = Set.of("BUDGET", "OUTLINE", "TASK", "REVIEW");

    private final SysUserMapper sysUserMapper;
    private final SecSectionMapper sectionMapper;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public List<PmProjectMemberVO> listByProject(Long projectId) {
        accessService.requireMember(projectId);
        List<PmProjectMember> members = list(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, projectId)
                .orderByAsc(PmProjectMember::getId));
        if (members.isEmpty()) {
            return List.of();
        }
        // 批量回填昵称/板块名, 避免 N+1
        List<Long> userIds = members.stream().map(PmProjectMember::getUserId).distinct().toList();
        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        List<String> codes = members.stream().map(PmProjectMember::getSectionCode)
                .filter(Objects::nonNull).distinct().toList();
        Map<String, SecSection> sectionMap = codes.isEmpty() ? Map.of()
                : sectionMapper.selectList(new LambdaQueryWrapper<SecSection>().in(SecSection::getCode, codes))
                        .stream().collect(Collectors.toMap(SecSection::getCode, Function.identity()));
        return members.stream().map(m -> {
            PmProjectMemberVO vo = new PmProjectMemberVO();
            BeanUtils.copyProperties(m, vo);
            SysUser user = userMap.get(m.getUserId());
            vo.setUserName(user != null ? user.getNickname() : null);
            SecSection section = m.getSectionCode() == null ? null : sectionMap.get(m.getSectionCode());
            vo.setSectionName(section != null ? section.getName() : null);
            return vo;
        }).toList();
    }

    @Override
    public void createMember(PmProjectMember member) {
        // 仅本项目负责人可添加成员/分配岗位，ADMIN 也不能绕过成员关系。
        requireDirector(member.getProjectId());
        validate(member);
        member.setId(null);
        if (PmProjectMember.DUTY_DIRECTOR.equals(member.getDuty())) {
            member.setPermission("BUDGET,OUTLINE,TASK,REVIEW");
        }
        save(member);
    }

    @Override
    public void updateMember(Long id, PmProjectMember member) {
        PmProjectMember exist = getById(id);
        if (exist == null) {
            throw new BizException("成员记录不存在");
        }
        requireDirector(exist.getProjectId());
        member.setId(id);
        validate(member);
        // 初始项目负责人的负责人身份不可撤销，也不可被编辑成其他岗位。
        PmProjectMember initial = getOne(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, exist.getProjectId())
                .eq(PmProjectMember::getDuty, PmProjectMember.DUTY_DIRECTOR)
                .orderByAsc(PmProjectMember::getId).last("LIMIT 1"));
        if (initial != null && initial.getId().equals(id)
                && !PmProjectMember.DUTY_DIRECTOR.equals(member.getDuty())) {
            throw new BizException("初始项目负责人不可被撤销");
        }
        member.setId(id);
        member.setProjectId(exist.getProjectId());
        if (PmProjectMember.DUTY_DIRECTOR.equals(member.getDuty())) {
            member.setPermission("BUDGET,OUTLINE,TASK,REVIEW");
        }
        updateById(member);
    }

    @Override
    public void deleteMember(Long id) {
        PmProjectMember exist = getById(id);
        if (exist == null) {
            throw new BizException("成员记录不存在");
        }
        requireDirector(exist.getProjectId());
        // 初始项目负责人(最早一条 DIRECTOR 记录)不可被撤销
        PmProjectMember initial = getOne(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, exist.getProjectId())
                .eq(PmProjectMember::getDuty, PmProjectMember.DUTY_DIRECTOR)
                .orderByAsc(PmProjectMember::getId)
                .last("LIMIT 1"));
        if (initial != null && initial.getId().equals(id)) {
            throw new BizException("初始项目负责人不可被撤销");
        }
        removeById(id);
    }

    /** 仅本项目负责人可维护成员，系统角色不参与项目鉴权。 */
    private void requireDirector(Long projectId) {
        accessService.requireDirector(projectId);
    }

    /** 参数校验: 项目/用户必填且用户须存在, 岗位合法, SECTION 岗位必须指定板块 */
    private void validate(PmProjectMember member) {
        if (member.getProjectId() == null || member.getUserId() == null) {
            throw new BizException("项目ID和用户ID不能为空");
        }
        if (!DUTIES.contains(member.getDuty())) {
            throw new BizException("非法岗位: " + member.getDuty());
        }
        if (PmProjectMember.DUTY_SECTION.equals(member.getDuty())
                && !StringUtils.hasText(member.getSectionCode())) {
            throw new BizException("板块专项负责人必须填写板块编码");
        }
        if (sysUserMapper.selectById(member.getUserId()) == null) {
            throw new BizException("成员用户不存在");
        }
        if (StringUtils.hasText(member.getPermission())) {
            List<String> permissions = List.of(member.getPermission().split(","));
            if (permissions.stream().anyMatch(p -> !PERMISSIONS.contains(p))) {
                throw new BizException("存在非法项目权限");
            }
        }
        Long duplicates = baseMapper.selectCount(new LambdaQueryWrapper<PmProjectMember>()
                .eq(PmProjectMember::getProjectId, member.getProjectId())
                .eq(PmProjectMember::getUserId, member.getUserId())
                .ne(member.getId() != null, PmProjectMember::getId, member.getId()));
        if (duplicates != null && duplicates > 0) {
            throw new BizException("该用户已是项目成员，请直接编辑其岗位与权限");
        }
    }
}
