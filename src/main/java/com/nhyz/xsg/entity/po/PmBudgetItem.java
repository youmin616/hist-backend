package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 预算科目 */
@Data
@TableName("pm_budget_item")
public class PmBudgetItem {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 父科目ID（parent_id） */
    private Long parentId;

    /** 科目名称（item_name） */
    private String itemName;

    /** 预算金额（amount） */
    private BigDecimal amount;

    /** 已用金额（used_amount） */
    private BigDecimal usedAmount;

    /** 备用金额：已锁定、待合同或付款使用的预算（reserved_amount） */
    private BigDecimal reservedAmount;

    /** 用途说明（purpose） */
    private String purpose;

    /** 单项审核状态: DRAFT待提交/PENDING审核中/APPROVED已通过/REJECTED已退回（review_status） */
    private String reviewStatus;

    /** 审核意见（review_remark） */
    private String reviewRemark;

    /** 提交人ID（submitter_id） */
    private Long submitterId;

    /** 提交审核时间（submit_time） */
    private LocalDateTime submitTime;

    /** 审核人ID（reviewer_id） */
    private Long reviewerId;

    /** 审核时间（review_time） */
    private LocalDateTime reviewTime;

    /** 排序（sort） */
    private Integer sort;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
