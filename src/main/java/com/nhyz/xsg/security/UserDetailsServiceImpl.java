package com.nhyz.xsg.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.entity.po.SysRole;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.entity.po.SysUserSection;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.mapper.SysUserRoleMapper;
import com.nhyz.xsg.mapper.SysUserSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * UserDetailsService 实现: 按用户名从数据库加载用户及其角色并组装为 LoginUser。
 * 登录认证与 JwtAuthFilter 均通过本类获取用户信息。
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserSectionMapper userSectionMapper;

    /**
     * 按用户名查询用户, 不存在则抛 UsernameNotFoundException（登录/认证失败）
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return buildLoginUser(user);
    }

    /**
     * 查询用户的角色编码并组装 LoginUser（经 sys_user_role 关联 sys_role）
     */
    public LoginUser buildLoginUser(SysUser user) {
        List<Long> roleIds = userRoleMapper.selectList(
                        new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()))
                .stream().map(SysUserRole::getRoleId).toList();
        List<String> roleCodes = roleIds.isEmpty() ? Collections.emptyList()
                : roleMapper.selectBatchIds(roleIds).stream().map(SysRole::getCode).toList();

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setPassword(user.getPassword());
        loginUser.setNickname(user.getNickname());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setStatus(user.getStatus());
        loginUser.setRoles(roleCodes);
        // 授权板块(EDITOR 板块级权限隔离, 无记录=不限制)
        List<String> sectionCodes = userSectionMapper.selectList(
                        new LambdaQueryWrapper<SysUserSection>().eq(SysUserSection::getUserId, user.getId()))
                .stream().map(SysUserSection::getSectionCode).toList();
        loginUser.setSections(sectionCodes);
        return loginUser;
    }
}
