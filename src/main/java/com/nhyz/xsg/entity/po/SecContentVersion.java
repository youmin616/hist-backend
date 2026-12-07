package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 板块内容版本 */
@Data
@TableName("sec_content_version")
public class SecContentVersion {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 内容ID（content_id） */
    private Long contentId;

    /** 版本号（version_no） */
    private Integer versionNo;

    /** 标题（title） */
    private String title;

    /** 内容（content） */
    private String content;

    /** 版本备注（remark） */
    private String remark;

    /** 操作人ID（operator_id） */
    private Long operatorId;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
