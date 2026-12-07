package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 门户设置 */
@Data
@TableName("portal_setting")
public class PortalSetting {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设置键（setting_key） */
    private String settingKey;

    /** 设置值（setting_value） */
    private String settingValue;

    /** 备注（remark） */
    private String remark;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
