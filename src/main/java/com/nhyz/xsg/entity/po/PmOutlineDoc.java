package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 纲要/设计方向版本 */
@Data
@TableName("pm_outline_doc")
public class PmOutlineDoc {

    /** 状态: DRAFT草稿 / REVIEWING审核中 / FINAL已定稿 */
    public static final String STATUS_DRAFT = "DRAFT";

    public static final String STATUS_REVIEWING = "REVIEWING";
    public static final String STATUS_FINAL = "FINAL";
    /** 修改中(审核退回或设计修改阶段) */
    public static final String STATUS_MODIFY = "MODIFY";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 文档类型(纲要/设计方向)（doc_type） */
    private String docType;

    /** 标题（title） */
    private String title;

    /** 内容（content） */
    private String content;

    /** 版本号（version_no） */
    private Integer versionNo;

    /** 状态: DRAFT草稿/REVIEWING审核中/FINAL已定稿（status） */
    private String status;

    /** 备注（remark） */
    private String remark;

    /** 创建人ID（creator_id） */
    private Long creatorId;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
