package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 投稿 */
@Data
@TableName("col_submission")
public class ColSubmission {

    /** 状态: PENDING待审核 / APPROVED已通过 / REJECTED已驳回 */
    public static final String STATUS_PENDING = "PENDING";

    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 征集活动ID（campaign_id） */
    private Long campaignId;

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

    /** 敏感内容标记: 1命中 0未命中（sensitive_flag） */
    private Integer sensitiveFlag;

    /** 命中词，逗号分隔，仅限后台详情展示（hit_words） */
    private String hitWords;

    /** 捐赠人信息（donor_info） */
    private String donorInfo;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
