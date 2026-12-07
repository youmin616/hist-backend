package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.PasswordDTO;
import com.nhyz.xsg.entity.dto.UserSaveDTO;
import com.nhyz.xsg.entity.po.SysUser;

/** 用户管理接口 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 分页查询用户(含角色ID列表)
     *
     * @param current 页码, 从 1 开始
     * @param size 每页条数
     * @param username 用户名模糊匹配, 可空
     * @param status 状态: 1启用 0停用, 可空
     * @return 用户分页结果, 每条记录已回填 roleIds
     */
    Page<SysUser> pageQuery(long current, long size, String username, Integer status);

    /**
     * 按ID查询用户(含角色ID列表)
     *
     * @param id 用户ID
     * @return 用户信息, 已回填 roleIds
     * @throws BizException 用户不存在
     */
    SysUser getByIdWithRoles(Long id);

    /** 公开注册：校验用户名、保存用户并分配默认普通用户角色。 */
    void register(com.nhyz.xsg.entity.dto.RegisterDTO dto);

    /**
     * 创建用户并分配角色; 未传密码时默认 123456, 未传状态时默认启用
     *
     * @param dto 用户保存参数
     * @throws BizException 用户名已存在
     */
    void createUser(UserSaveDTO dto);

    /**
     * 更新用户并重设角色(先删后插全量替换)
     *
     * @param dto 用户保存参数, id 必填; 传 null 的 status 保持不变
     * @throws BizException 用户ID为空 / 用户不存在 / 用户名与他人重复
     */
    void updateUser(UserSaveDTO dto);

    /**
     * 逻辑删除用户(禁止删自己和 admin), 同时清理用户角色关联
     *
     * @param id 用户ID
     * @throws BizException 用户不存在 / 删除 admin / 删除当前登录账号
     */
    void deleteUser(Long id);

    /**
     * 启用/停用用户(内置 admin 不允许停用)
     *
     * @param id 用户ID
     * @param status 状态: 1启用 0停用
     * @throws BizException status 非法 / 用户不存在 / 停用 admin
     */
    void updateStatus(Long id, Integer status);

    /**
     * 重置密码为 123456(BCrypt 加密存储)
     *
     * @param id 用户ID
     * @throws BizException 用户不存在
     */
    void resetPassword(Long id);

    /**
     * 修改自己的密码(校验旧密码)
     *
     * @param userId 当前用户ID
     * @param dto 旧密码与新密码
     * @throws BizException 用户不存在 / 旧密码不正确
     */
    void changePassword(Long userId, PasswordDTO dto);
}
