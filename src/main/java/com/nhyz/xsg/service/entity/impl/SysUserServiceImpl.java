package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.dto.PasswordDTO;
import com.nhyz.xsg.entity.dto.RegisterDTO;
import com.nhyz.xsg.entity.dto.UserSaveDTO;
import com.nhyz.xsg.entity.po.SysUser;
import com.nhyz.xsg.entity.po.SysUserRole;
import com.nhyz.xsg.entity.po.SysUserSection;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SysRoleMapper;
import com.nhyz.xsg.mapper.SysUserMapper;
import com.nhyz.xsg.mapper.SysUserRoleMapper;
import com.nhyz.xsg.mapper.SysUserSectionMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.SysUserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理实现: 用户 CRUD、角色分配与密码管理。 用户-角色为一对多(sys_user_role), 查询时统一回填 roleIds; 内置 admin 账号禁止删除/停用,
 * 任何操作不允许删除当前登录账号。
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser>
        implements SysUserService {

    private static final String DEFAULT_PASSWORD = "123456";
    private static final String ADMIN_USERNAME = "admin";

    private final SysUserRoleMapper userRoleMapper;
    private final SysUserSectionMapper userSectionMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<SysUser> pageQuery(long current, long size, String username, Integer status) {
        Page<SysUser> result =
                baseMapper.selectPageByCondition(new Page<>(current, size), username, status);
        fillRoleIds(result.getRecords());
        return result;
    }

    @Override
    public SysUser getByIdWithRoles(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        fillRoleIds(List.of(user));
        return user;
    }

    @Override
    @Transactional
    public void createUser(UserSaveDTO dto) {
        Long count = baseMapper.countByUsername(dto.getUsername());
        if (count != null && count > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        // 未传密码时落回默认密码, 统一走 BCrypt 加密
        String rawPassword =
                StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : DEFAULT_PASSWORD;
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(dto.getNickname());
        user.setAvatar(dto.getAvatar());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        save(user);
        saveUserRoles(user.getId(), dto.getRoleIds());
        saveUserSections(user.getId(), dto.getSectionCodes());
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        Long count = baseMapper.countByUsername(dto.getUsername());
        if (count != null && count > 0) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(
                StringUtils.hasText(dto.getNickname()) ? dto.getNickname() : dto.getUsername());
        user.setStatus(1);
        save(user);
        // 默认只读观察员角色
        com.nhyz.xsg.entity.po.SysRole viewer = roleMapper.selectByCode("VIEWER");
        if (viewer != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(viewer.getId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional
    public void updateUser(UserSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BizException("用户ID不能为空");
        }
        SysUser exist = getById(dto.getId());
        if (exist == null) {
            throw new BizException("用户不存在");
        }
        // 用户名不允许与他人重复
        Long dup = baseMapper.countByUsernameExcludeId(dto.getUsername(), dto.getId());
        if (dup != null && dup > 0) {
            throw new BizException("用户名已存在");
        }
        exist.setUsername(dto.getUsername());
        exist.setNickname(dto.getNickname());
        exist.setAvatar(dto.getAvatar());
        exist.setPhone(dto.getPhone());
        exist.setEmail(dto.getEmail());
        if (dto.getStatus() != null) {
            exist.setStatus(dto.getStatus());
        }
        updateById(exist);

        // 角色关联全量替换: 先删旧关联再按提交的 roleIds 重新插入
        userRoleMapper.deleteByUserId(dto.getId());
        saveUserRoles(dto.getId(), dto.getRoleIds());
        // 授权板块全量替换: 先删后插, 空列表=不限制
        userSectionMapper.deleteByUserId(dto.getId());
        saveUserSections(dto.getId(), dto.getSectionCodes());
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        // 内置管理员账号不允许删除
        if (ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BizException("内置管理员账号不允许删除");
        }
        // 不允许删除当前登录账号, 避免把自己踢出系统
        if (id.equals(SecurityUtil.getUserId())) {
            throw new BizException("不能删除当前登录账号");
        }
        removeById(id);
        // 用户删除后同步清理其角色关联与授权板块
        userRoleMapper.deleteByUserId(id);
        userSectionMapper.deleteByUserId(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException("status 只能为 0 或 1");
        }
        SysUser user = getById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (ADMIN_USERNAME.equals(user.getUsername()) && status == 0) {
            // admin 是系统最后兜底账号, 停掉会导致无人能管后台
            throw new BizException("内置管理员账号不允许停用");
        }
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        updateById(user);
    }

    @Override
    public void changePassword(Long userId, PasswordDTO dto) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BizException("旧密码不正确");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        updateById(user);
    }

    /** 批量写入用户角色关联(逐条 insert, 关联量小无需批量优化) */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    /** 批量写入授权板块(sys_user_section, 空列表跳过) */
    private void saveUserSections(Long userId, List<String> sectionCodes) {
        if (sectionCodes == null || sectionCodes.isEmpty()) {
            return;
        }
        for (String sectionCode : sectionCodes) {
            SysUserSection userSection = new SysUserSection();
            userSection.setUserId(userId);
            userSection.setSectionCode(sectionCode);
            userSectionMapper.insert(userSection);
        }
    }

    /** 按 userId 分组回填每个用户的角色ID列表与授权板块(一次 in 查询, 避免 N+1) */
    private void fillRoleIds(List<SysUser> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        List<Long> userIds = users.stream().map(SysUser::getId).toList();
        List<SysUserRole> relations = userRoleMapper.selectByUserIds(userIds);
        Map<Long, List<Long>> roleIdMap =
                relations.stream()
                        .collect(
                                Collectors.groupingBy(
                                        SysUserRole::getUserId,
                                        Collectors.mapping(
                                                SysUserRole::getRoleId, Collectors.toList())));
        List<Long> roleIds = relations.stream().map(SysUserRole::getRoleId).distinct().toList();
        Map<Long, com.nhyz.xsg.entity.po.SysRole> roleMap =
                roleIds.isEmpty()
                        ? Map.of()
                        : roleMapper.selectBatchIds(roleIds).stream()
                                .collect(
                                        Collectors.toMap(
                                                com.nhyz.xsg.entity.po.SysRole::getId,
                                                java.util.function.Function.identity()));
        List<SysUserSection> sections = userSectionMapper.selectByUserIds(userIds);
        Map<Long, List<String>> sectionMap =
                sections.stream()
                        .collect(
                                Collectors.groupingBy(
                                        SysUserSection::getUserId,
                                        Collectors.mapping(
                                                SysUserSection::getSectionCode,
                                                Collectors.toList())));
        for (SysUser user : users) {
            user.setRoleIds(roleIdMap.getOrDefault(user.getId(), Collections.emptyList()));
            user.setRoles(
                    user.getRoleIds().stream()
                            .map(roleMap::get)
                            .filter(java.util.Objects::nonNull)
                            .toList());
            user.setSectionCodes(sectionMap.getOrDefault(user.getId(), Collections.emptyList()));
        }
    }
}
