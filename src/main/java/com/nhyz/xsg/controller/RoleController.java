package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.entity.SysRoleService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 角色管理 */
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService roleService;

    /** 查询启用角色列表（GET /system/role/list，仅 ADMIN）。 */
    @GetMapping("/list")
    public R<List<SysRole>> list() {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可查询角色列表");
        }
        return R.ok(roleService.listEnabled());
    }

    /**
     * 分页查询角色列表（GET /system/role/page，仅 ADMIN）<br>
     * 参数：current/size 分页；name 角色名模糊筛选。
     */
    @GetMapping("/page")
    public R<PageResult<SysRole>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String name) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可查询角色列表");
        }
        Page<SysRole> page = roleService.pageQuery(current, size, name);
        return R.ok(PageResult.of(page));
    }

    /**
     * 新增角色（POST /system/role，需登录）<br>
     * 参数 role：角色编码、名称、状态等。
     */
    @PostMapping
    @OpLog(value = "新增角色", module = "角色管理")
    public R<Void> create(@RequestBody SysRole role) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可新增角色");
        }
        roleService.createRole(role);
        return R.ok();
    }

    /**
     * 修改角色（PUT /system/role，需登录）<br>
     * 参数 role：必含 id。
     */
    @PutMapping
    @OpLog(value = "修改角色", module = "角色管理")
    public R<Void> update(@RequestBody SysRole role) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可修改角色");
        }
        roleService.updateRole(role);
        return R.ok();
    }

    /** 删除角色（DELETE /system/role/{id}，需登录） */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除角色", module = "角色管理")
    public R<Void> delete(@PathVariable Long id) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可删除角色");
        }
        roleService.deleteRole(id);
        return R.ok();
    }
}
