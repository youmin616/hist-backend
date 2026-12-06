package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.PmRequirement;
import com.nhyz.xsg.mapper.PmRequirementMapper;
import com.nhyz.xsg.service.entity.PmRequirementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 意向需求存档实现: 各部门意向需求登记与评估状态管理
 */
@Service
@RequiredArgsConstructor
public class PmRequirementServiceImpl extends ServiceImpl<PmRequirementMapper, PmRequirement>
        implements PmRequirementService {

    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    @Override
    public Page<PmRequirement> pageQuery(long current, long size, Long projectId, String status) {
        if (projectId == null) {
            throw new BizException("项目ID不能为空");
        }
        accessService.requireMember(projectId);
        return page(new Page<>(current, size), new LambdaQueryWrapper<PmRequirement>()
                .eq(PmRequirement::getProjectId, projectId)
                .eq(StringUtils.hasText(status), PmRequirement::getStatus, status)
                .orderByDesc(PmRequirement::getId));
    }

    @Override
    public void createRequirement(PmRequirement requirement) {
        if (requirement.getProjectId() == null || !StringUtils.hasText(requirement.getTitle())) {
            throw new BizException("项目ID和需求标题不能为空");
        }
        accessService.requireMember(requirement.getProjectId());
        requirement.setId(null);
        requirement.setStatus(PmRequirement.STATUS_NEW);
        save(requirement);
    }

    @Override
    public void updateRequirement(PmRequirement requirement) {
        if (requirement.getId() == null) {
            throw new BizException("需求ID不能为空");
        }
        PmRequirement exist = getById(requirement.getId());
        if (exist == null) {
            throw new BizException("意向需求不存在");
        }
        accessService.requireMember(exist.getProjectId());
        requirement.setProjectId(exist.getProjectId());
        updateById(requirement);
    }

    @Override
    public void deleteRequirement(Long id) {
        PmRequirement exist = getById(id);
        if (exist == null) {
            throw new BizException("意向需求不存在");
        }
        accessService.requireMember(exist.getProjectId());
        removeById(id);
    }
}
