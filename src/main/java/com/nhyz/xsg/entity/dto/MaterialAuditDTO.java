package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI素材审核请求参数
 */
@Data
public class MaterialAuditDTO {

    /** 审核动作: ADOPT采用 / DISCARD废弃 */
    @NotBlank(message = "action 不能为空")
    private String action;

    /** 审核意见（audit_remark） */
    private String auditRemark;
}
