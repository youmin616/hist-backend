package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户授权板块(EDITOR 板块级权限隔离; 无记录表示不限制)
 */
@Data
@TableName("sys_user_section")
public class SysUserSection {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（user_id） */
    private Long userId;

    /** 授权板块编码（section_code） */
    private String sectionCode;
}
