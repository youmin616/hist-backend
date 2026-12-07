package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 板块内容 */
@Data
@TableName("sec_content")
public class SecContent {

    /** 状态机: DRAFT→REVIEW1→REVIEW2→REVIEW3→PUBLISHED; 另 OFFLINE/ARCHIVED */
    public static final String STATUS_DRAFT = "DRAFT";

    public static final String STATUS_REVIEW1 = "REVIEW1";
    public static final String STATUS_REVIEW2 = "REVIEW2";
    public static final String STATUS_REVIEW3 = "REVIEW3";
    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_OFFLINE = "OFFLINE";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 板块ID（section_id） */
    private Long sectionId;

    /** 标题（title） */
    private String title;

    /** 正文（content） */
    private String content;

    /** 内容类型: ARTICLE图文 / VIDEO视频 / ALBUM图集（content_type） */
    private String contentType;

    /** 封面文件ID（cover_file_id） */
    private Long coverFileId;

    /** 是否置顶: 1是 0否（is_top） */
    private Integer isTop;

    /** 发布时间（publish_time） */
    private LocalDateTime publishTime;

    /** 状态: DRAFT草稿/REVIEW1待初审/REVIEW2待复审/REVIEW3待终审/PUBLISHED已发布/OFFLINE已下架/ARCHIVED已归档（status） */
    private String status;

    /** 创建人ID（creator_id） */
    private Long creatorId;

    /** 审核人ID（auditor_id） */
    private Long auditorId;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 敏感内容标记: 1命中 0未命中（sensitive_flag） */
    private Integer sensitiveFlag;

    /** 命中词，逗号分隔，仅限后台详情展示（hit_words） */
    private String hitWords;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
