package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 预算科目树节点视图
 */
@Data
public class BudgetTreeNodeVO {

    /** 主键（id） */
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

    /** 子科目列表 */
    private List<BudgetTreeNodeVO> children = new ArrayList<>();
}
