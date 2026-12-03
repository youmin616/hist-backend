package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI素材列表项视图(不含正文)
 */
@Data
public class AiMaterialVO {

    /** 主键（id） */
    private Long id;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 标题（title） */
    private String title;

    /** 摘要（summary） */
    private String summary;

    /** 来源URL（source_url） */
    private String sourceUrl;

    /** 来源名称（source_name） */
    private String sourceName;

    /** AI标签（ai_tags） */
    private String aiTags;

    /** 状态: PENDING待审/ADOPTED已采用/DISCARDED已废弃（status） */
    private String status;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 采集时间（collected_at） */
    /** 人物线索(逗号分隔) */
    private String persons;

    /** 事件线索(逗号分隔) */
    private String events;

    /** 年份线索(逗号分隔) */
    private String years;

    private LocalDateTime collectedAt;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
