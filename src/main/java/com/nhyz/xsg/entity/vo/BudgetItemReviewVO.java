package com.nhyz.xsg.entity.vo;

import com.nhyz.xsg.entity.po.PmBudgetItem;

import lombok.Data;
import lombok.EqualsAndHashCode;

/** 单项预算审核视图，补充项目、提交人和审核人姓名。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BudgetItemReviewVO extends PmBudgetItem {
    /** 项目名称 */
    private String projectName;
    /** 提交人姓名 */
    private String submitterName;
    /** 审核人姓名 */
    private String reviewerName;
}
