package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投稿列表项视图
 */
@Data
public class SubmissionVO {

    /** 主键（id） */
    private Long id;

    /** 征集活动ID（campaign_id） */
    private Long campaignId;

    /** 征集活动标题(联 col_campaign) */
    private String campaignTitle;

    /** 投稿人姓名（contributor_name） */
    private String contributorName;

    /** 联系方式（contact） */
    private String contact;

    /** 是否匿名: 1是 0否（is_anonymous） */
    private Integer isAnonymous;

    /** 资料类型: IMAGE/TEXT/VIDEO/OBJECT/OTHER（material_type） */
    private String materialType;

    /** 资料标题（title） */
    private String title;

    /** 资料描述（description） */
    private String description;

    /** 所属年代（era） */
    private String era;

    /** 状态: PENDING待审/APPROVED通过/REJECTED驳回（status） */
    private String status;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 敏感内容标记: 1命中 0未命中 */
    private Integer sensitiveFlag;

    /** 捐赠人信息（donor_info） */
    private String donorInfo;

    /** 附件数(统计 col_submission_file) */
    private Long fileCount;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
