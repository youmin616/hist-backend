package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** AI探查来源(RSS) */
@Data
@TableName("ai_source")
public class AiSource {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 来源名称（source_name） */
    private String sourceName;

    /** 来源URL(RSS/Atom)（source_url） */
    private String sourceUrl;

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
