package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.service.entity.SysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

/**
 * 角色管理实现: 内置角色受保护,
 * 不允许删除或修改编码, 防止系统权限模型被破坏。
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    /** 内置角色编码, 不允许删除/修改 code */
    private static final Set<String> BUILT_IN_CODES = Set.of(
            "ADMIN", "VIEWER", "SECTION_EDITOR", "FULL_EDITOR", "LIB_EDITOR",
            "INTERNAL_AUDITOR", "EXTERNAL_AUDITOR");

    @Override
    public List<SysRole> listEnabled() {
        return list(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getId));
    }

    @Override
    public Page<SysRole> pageQuery(long current, long size, String name) {
        return page(new Page<>(current, size), new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(name), SysRole::getName, name)
                .orderByAsc(SysRole::getId));
    }

    @Override
    public void createRole(SysRole role) {
        role.setId(null);
        if (!StringUtils.hasText(role.getCode()) || !StringUtils.hasText(role.getName())) {
            throw new BizException("角色编码和名称不能为空");
        }
        Long dup = count(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, role.getCode()));
        if (dup != null && dup > 0) {
            throw new BizException("角色编码已存在");
        }
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        save(role);
    }

    @Override
    public void updateRole(SysRole role) {
        if (role.getId() == null) {
            throw new BizException("角色ID不能为空");
        }
        SysRole exist = getById(role.getId());
        if (exist == null) {
            throw new BizException("角色不存在");
        }
        if (BUILT_IN_CODES.contains(exist.getCode()) && !exist.getCode().equals(role.getCode())) {
            throw new BizException("内置角色不允许修改编码");
        }
        Long dup = count(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, role.getCode())
                .ne(SysRole::getId, role.getId()));
        if (dup != null && dup > 0) {
            throw new BizException("角色编码已存在");
        }
        // code 传空视为不修改, 保留原编码
        role.setCode(StringUtils.hasText(role.getCode()) ? role.getCode() : exist.getCode());
        updateById(role);
    }

    @Override
    public void deleteRole(Long id) {
        SysRole role = getById(id);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        if (BUILT_IN_CODES.contains(role.getCode())) {
            throw new BizException("内置角色不允许删除");
        }
        removeById(id);
    }
}
