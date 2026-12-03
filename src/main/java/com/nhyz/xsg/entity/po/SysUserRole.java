package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户-角色关联
 */
@Data
@TableName("sys_user_role")
public class SysUserRole {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 角色ID（role_id） */
    private Long roleId;
}
