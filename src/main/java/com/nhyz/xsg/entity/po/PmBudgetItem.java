package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 预算科目
 */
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

    /** 锁定金额（reserved_amount） */
    private BigDecimal reservedAmount;

    /** 用途说明（purpose） */
    private String purpose;

    /** 排序（sort） */
    private Integer sort;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic
    private Integer deleted;
}
