package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 预算费用使用登记请求参数
 */
@Data
public class BudgetUseDTO {

    /** 本次使用金额（累加到 used_amount） */
    @NotNull(message = "金额不能为空")
    private java.math.BigDecimal amount;
}
