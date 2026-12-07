package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 纲要评审意见 */
@Data
@TableName("pm_outline_review")
public class PmOutlineReview {

    /** 结论: 同意 / 退回 / 建议 */
    public static final String RESULT_APPROVE = "APPROVE";

    public static final String RESULT_REJECT = "REJECT";
    public static final String RESULT_COMMENT = "COMMENT";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 纲要文档ID（outline_id） */
    private Long outlineId;

    /** 评审人ID（reviewer_id） */
    private Long reviewerId;

    /** 评审意见（opinion） */
    private String opinion;

    /** 结论: APPROVE同意/REJECT退回/COMMENT建议（result） */
    private String result;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
