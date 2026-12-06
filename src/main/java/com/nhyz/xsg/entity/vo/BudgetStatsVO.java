package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 预算统计返回视图
 */
@Data
public class BudgetStatsVO {

    /** 项目预算总额（budget_total） */
    private BigDecimal budgetTotal;

    /** 一级科目预算合计 */
    private BigDecimal totalAmount;

    /** 已用合计 */
    private BigDecimal usedTotal;

    /** 锁定合计 */
    private BigDecimal reservedTotal;

    /** 剩余(预算总额-已用) */
    private BigDecimal remaining;

    /** 待使用(预算总额-已用-预留) */
    private BigDecimal availableTotal;

    /** 使用率(整数百分比) */
    private Integer usedPercent;

    /** 超支科目(used_amount>amount) */
    private List<OverBudgetItem> overBudgetItems;

    /**
     * 超支科目项
     */
    @Data
    public static class OverBudgetItem {
        /** 科目ID（id） */
        private Long id;
        /** 科目名称（item_name） */
        private String itemName;
        /** 预算金额（amount） */
        private BigDecimal amount;
        /** 已用金额（used_amount） */
        private BigDecimal usedAmount;
    }
}
