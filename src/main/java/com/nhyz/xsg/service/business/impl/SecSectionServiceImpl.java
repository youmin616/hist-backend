package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.SecSectionService;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/** 板块业务服务实现。 */
@Service
public class SecSectionServiceImpl extends ServiceImpl<SecSectionMapper, SecSection>
        implements SecSectionService {

    @Override
    public List<SecSection> listForCurrentUser() {
        // 普通用户只取启用板块；管理员在板块管理中需要看到并重新启用停用板块。
        boolean all = SecurityUtil.hasRole("ADMIN");
        return baseMapper.selectByStatus(all ? null : 1);
    }

    @Override
    public List<SecSection> listEnabled() {
        return baseMapper.selectByStatus(1);
    }

    @Override
    public SecSection createSection(SecSection section) {
        requireAdmin();
        if (!StringUtils.hasText(section.getCode()) || !section.getCode().matches("[A-Z0-9_]+")) {
            throw new BizException("板块编码需为大写字母/数字/下划线组合");
        }
        if (!StringUtils.hasText(section.getName())) {
            throw new BizException("板块名称不能为空");
        }
        SecSection duplicate = baseMapper.selectByCode(section.getCode());
        if (duplicate != null) {
            throw new BizException("板块编码已存在: " + section.getCode());
        }
        if (section.getStatus() == null) {
            section.setStatus(1);
        }
        if (section.getSort() == null) {
            section.setSort(99);
        }
        section.setId(null);
        save(section);
        return section;
    }

    @Override
    public void updateSection(Long id, SecSection section) {
        requireAdmin();
        SecSection exist = getById(id);
        if (exist == null) {
            throw new BizException("板块不存在");
        }
        // 编码不可改，防止历史内容关联失效
        section.setCode(null);
        updateById(section);
    }

    /** 板块结构属于全站基础配置，仅超级管理员可修改。 */
    private void requireAdmin() {
        if (!SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可管理板块");
        }
    }
}
