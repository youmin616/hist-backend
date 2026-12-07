package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** AI素材池 */
@Data
@TableName("ai_material")
public class AiMaterial {

    /** 状态: PENDING待审核 / ADOPTED已采用 / DISCARDED已废弃 */
    public static final String STATUS_PENDING = "PENDING";

    public static final String STATUS_ADOPTED = "ADOPTED";
    public static final String STATUS_DISCARDED = "DISCARDED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 标题（title） */
    private String title;

    /** 摘要（summary） */
    private String summary;

    /** 来源URL（source_url） */
    private String sourceUrl;

    /** 本地原始图片或扫描件ID；采用时随资料一并入库（file_id） */
    private Long fileId;

    /** 来源名称（source_name） */
    private String sourceName;

    /** 正文（content） */
    private String content;

    /** AI标签（ai_tags） */
    private String aiTags;

    /** 状态: PENDING待审/ADOPTED已采用/DISCARDED已废弃（status） */
    private String status;

    /** 已生成的板块内容ID，用于防止重复转换（content_id） */
    private Long contentId;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 人物线索(逗号分隔)（persons） */
    private String persons;

    /** 事件线索(逗号分隔)（events） */
    private String events;

    /** 年份线索(逗号分隔)（years） */
    private String years;

    /** 采集时间（collected_at） */
    private LocalDateTime collectedAt;

    /** 素材负责人用户ID（assignee_id） */
    private Long assigneeId;

    /** 最近分派时间（assigned_at） */
    private LocalDateTime assignedAt;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
