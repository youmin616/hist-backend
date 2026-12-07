package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.SysRole;

import java.util.List;

/** 角色管理接口 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 查询全部启用角色(供用户分配角色下拉等场景)
     *
     * @return 启用角色列表, 按 id 升序
     */
    List<SysRole> listEnabled();

    /** 按唯一角色编码查询角色。 */
    SysRole getByCode(String code);

    /**
     * 分页查询角色
     *
     * @param current 页码, 从 1 开始
     * @param size 每页条数
     * @param name 角色名称模糊匹配, 可空
     * @return 角色分页结果
     */
    Page<SysRole> pageQuery(long current, long size, String name);

    /**
     * 创建角色(未传状态时默认启用)
     *
     * @param role 角色信息, code/name 必填
     * @throws BizException 编码或名称为空 / 角色编码已存在
     */
    void createRole(SysRole role);

    /**
     * 更新角色(内置角色禁止改 code)
     *
     * @param role 角色信息, id 必填; code 传空则保留原编码
     * @throws BizException 角色ID为空 / 角色不存在 / 内置角色改编码 / 编码与他人重复
     */
    void updateRole(SysRole role);

    /**
     * 删除角色(内置角色禁止删除)
     *
     * @param id 角色ID
     * @throws BizException 角色不存在 / 内置角色不允许删除
     */
    void deleteRole(Long id);
}
