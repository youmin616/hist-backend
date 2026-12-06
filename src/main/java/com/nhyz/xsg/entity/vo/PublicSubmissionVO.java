package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公开征集记录视图，仅包含允许公开展示的字段。
 */
@Data
public class PublicSubmissionVO {

    /** 投稿ID */
    private Long id;

    /** 征集活动ID */
    private Long campaignId;

    /** 资料标题 */
    private String title;

    /** 资料类型 */
    private String materialType;

    /** 所属年代 */
    private String era;

    /** 资料描述 */
    private String description;

    /** 公开捐赠人姓名，匿名投稿固定为“匿名” */
    private String donorName;

    /** 投稿时间 */
    private LocalDateTime createTime;
}
