package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 角色 */
@Data
@TableName("sys_role")
public class SysRole {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色编码(唯一)（code） */
    private String code;

    /** 角色名称（name） */
    private String name;

    /** 角色描述（description） */
    private String description;

    /** 状态: 1启用 0停用（status） */
    private Integer status;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
