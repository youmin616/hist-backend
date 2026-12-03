package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 纲要评审意见视图(含评审人姓名)
 */
@Data
public class OutlineReviewVO {

    /** 主键（id） */
    private Long id;

    /** 纲要文档ID（outline_id） */
    private Long outlineId;

    /** 评审人ID（reviewer_id） */
    private Long reviewerId;

    /** 评审人昵称(联 sys_user) */
    private String reviewerName;

    /** 评审意见（opinion） */
    private String opinion;

    /** 结论: APPROVE同意/REJECT退回/COMMENT建议（result） */
    private String result;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
