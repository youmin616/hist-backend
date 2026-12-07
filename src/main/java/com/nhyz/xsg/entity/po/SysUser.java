package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 用户 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录账号（username） */
    private String username;

    /** 密码(BCrypt)（password） */
    @JsonIgnore private String password;

    /** 昵称/姓名（nickname） */
    private String nickname;

    /** 头像URL（avatar） */
    private String avatar;

    /** 手机号（phone） */
    private String phone;

    /** 邮箱（email） */
    private String email;

    /** 状态: 1启用 0停用（status） */
    private Integer status;

    /** 最后登录时间（last_login_time） */
    private LocalDateTime lastLoginTime;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic @JsonIgnore private Integer deleted;

    /** 角色ID列表(非表字段, 查询时填充) */
    @TableField(exist = false)
    private List<Long> roleIds;

    /** 角色明细(非表字段)，供管理端展示一个账号拥有的多个权限身份。 */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 授权板块编码列表(非表字段, 查询时填充; 空列表=不限制) */
    @TableField(exist = false)
    private List<String> sectionCodes;
}
