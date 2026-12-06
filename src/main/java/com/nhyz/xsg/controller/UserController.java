package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.UserSaveDTO;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.service.entity.SysUserService;
import jakarta.validation.Valid;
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

/**
 * 用户管理
 */
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;
    private final SysRoleMapper roleMapper;

    /**
     * 分页查询用户列表（GET /system/user/page，需登录的管理端用户）<br>
     * 参数：current/size 分页；username 用户名模糊筛选；status 账号状态筛选。
     */
    @GetMapping("/page")
    public R<PageResult<SysUser>> page(@RequestParam(defaultValue = "1") long current,
                                       @RequestParam(defaultValue = "10") long size,
                                       @RequestParam(required = false) String username,
                                       @RequestParam(required = false) Integer status) {
        // 所有登录用户均可查看账号职责；非管理员不返回手机号与邮箱。
        Page<SysUser> page = userService.pageQuery(current, size, username, status);
        // 非 ADMIN 隐藏手机号与邮箱（内部审核员/全板块编辑员只读选派，不允许查看敏感信息）
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            page.getRecords().forEach(u -> {
                u.setPhone(null);
                u.setEmail(null);
            });
        }
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询用户详情（GET /system/user/{id}，需登录）<br>
     * 返回用户信息及其关联角色，供编辑回显。
     */
    @GetMapping("/{id}")
    public R<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getByIdWithRoles(id);
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            user.setPhone(null);
            user.setEmail(null);
        }
        return R.ok(user);
    }

    /**
     * 新增用户（POST /system/user，需登录）<br>
     * 参数 dto：账号、昵称、角色等；密码由服务端初始化/加密。
     */
    @PostMapping
    @OpLog(value = "新增用户", module = "用户管理")
    public R<Void> create(@Valid @RequestBody UserSaveDTO dto) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可新增用户，其他用户请通过公开注册");
        }
        userService.createUser(dto);
        return R.ok();
    }

    /** 按角色编码查角色ID（选派权限校验用） */
    private Long roleIdOf(String code) {
        return roleMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.nhyz.xsg.entity.po.SysRole>()
                .eq(com.nhyz.xsg.entity.po.SysRole::getCode, code)).getId();
    }

    /**
     * 修改用户（PUT /system/user，需登录）<br>
     * 参数 dto：必含 id，可更新昵称、角色、状态等基础信息。
     */
    @PutMapping
    @OpLog(value = "修改用户", module = "用户管理")
    public R<Void> update(@Valid @RequestBody UserSaveDTO dto) {
        if (!com.nhyz.xsg.security.SecurityUtil.canManageUsers()) {
            throw new BizException(403, "无用户管理权限");
        }
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            java.util.Set<Long> allowed = new java.util.HashSet<>();
            if (com.nhyz.xsg.security.SecurityUtil.hasRole("INTERNAL_AUDITOR")) {
                allowed.add(roleIdOf("EXTERNAL_AUDITOR"));
            }
            if (com.nhyz.xsg.security.SecurityUtil.hasRole("FULL_EDITOR")) {
                allowed.add(roleIdOf("SECTION_EDITOR"));
                allowed.add(roleIdOf("LIB_EDITOR"));
            }
            if (dto.getRoleIds() == null || dto.getRoleIds().isEmpty() || !allowed.containsAll(dto.getRoleIds())) {
                throw new BizException(403, "只能选择当前账号有权选派的角色");
            }
            // 有限选派只做角色追加，不允许擦除原角色、个人资料或原有板块授权。
            SysUser existing = userService.getByIdWithRoles(dto.getId());
            java.util.Set<Long> mergedRoles = new java.util.LinkedHashSet<>();
            if (existing.getRoleIds() != null) {
                mergedRoles.addAll(existing.getRoleIds());
            }
            mergedRoles.addAll(dto.getRoleIds());
            dto.setRoleIds(new java.util.ArrayList<>(mergedRoles));
            dto.setUsername(existing.getUsername());
            dto.setNickname(existing.getNickname());
            dto.setPhone(existing.getPhone());
            dto.setEmail(existing.getEmail());
            dto.setStatus(existing.getStatus());
            if (!com.nhyz.xsg.security.SecurityUtil.hasRole("FULL_EDITOR")) {
                dto.setSectionCodes(existing.getSectionCodes());
            }
        }
        userService.updateUser(dto);
        return R.ok();
    }

    /**
     * 删除用户（DELETE /system/user/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除用户", module = "用户管理")
    public R<Void> delete(@PathVariable Long id) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可删除用户");
        }
        userService.deleteUser(id);
        return R.ok();
    }

    /**
     * 启用/停用用户（PUT /system/user/{id}/status，需登录）<br>
     * 参数 status：1 启用、0 停用；停用后该账号无法登录。
     */
    @PutMapping("/{id}/status")
    @OpLog(value = "启用/停用用户", module = "用户管理")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可启用/停用用户");
        }
        userService.updateStatus(id, status);
        return R.ok();
    }

    /**
     * 重置用户密码（PUT /system/user/{id}/reset-password，需登录）<br>
     * 将密码重置为系统默认初始密码。
     */
    @PutMapping("/{id}/reset-password")
    @OpLog(value = "重置密码", module = "用户管理")
    public R<Void> resetPassword(@PathVariable Long id) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可重置密码");
        }
        userService.resetPassword(id);
        return R.ok();
    }
}
