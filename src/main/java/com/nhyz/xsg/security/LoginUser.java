package com.nhyz.xsg.security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 登录用户信息: Spring Security 的 UserDetails 实现,
 * 同时携带业务需要的基础字段（昵称、头像、角色编码）,
 * 认证通过后存入 SecurityContext, 由 SecurityUtil 静态读取。
 */
@Data
public class LoginUser implements UserDetails {

    /** 用户 ID（sys_user.id） */
    private Long userId;
    /** 登录账号 */
    private String username;
    /** 加密后的密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像地址 */
    private String avatar;
    /** 状态: 1启用 0停用 */
    private Integer status;
    /** 角色编码列表 */
    private List<String> roles;
    /** 授权板块编码列表(EDITOR 板块级权限隔离; 空列表表示不限制) */
    private List<String> sections;

    /** 将角色编码转为 Spring Security 权限, 统一加 ROLE_ 前缀以配合 hasRole() 使用 */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roles == null) {
            return List.of();
        }
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    /** 账号不过期（本系统不做账号过期控制） */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** 账号未锁定（本系统不做账号锁定控制） */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** 凭证不过期（本系统不做密码过期控制） */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** status = 1 视为启用; 停用账号即使 token 有效也无法通过认证 */
    @Override
    public boolean isEnabled() {
        return status != null && status == 1;
    }
}
