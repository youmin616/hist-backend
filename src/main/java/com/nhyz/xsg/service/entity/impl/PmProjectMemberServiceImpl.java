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

    /** 合法岗位编码 */
    private static final Set<String> DUTIES = Set.of(
            PmProjectMember.DUTY_DIRECTOR, PmProjectMember.DUTY_TECH,
            PmProjectMember.DUTY_PLAN, PmProjectMember.DUTY_DATA, PmProjectMember.DUTY_SECTION);

    private final SysUserMapper sysUserMapper;
    private final SecSectionMapper sectionMapper;

    @Override
    public List<PmProjectMemberVO> listByProject(Long projectId) {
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
        validate(member);
        member.setId(null);
        save(member);
    }

    @Override
    public void updateMember(Long id, PmProjectMember member) {
        PmProjectMember exist = getById(id);
        if (exist == null) {
            throw new BizException("成员记录不存在");
        }
        validate(member);
        member.setId(id);
        member.setProjectId(exist.getProjectId());
        updateById(member);
    }

    @Override
    public void deleteMember(Long id) {
        if (getById(id) == null) {
            throw new BizException("成员记录不存在");
        }
        removeById(id);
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
    }
}
