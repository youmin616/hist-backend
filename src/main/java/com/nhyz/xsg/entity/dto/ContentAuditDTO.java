package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 内容三级审核请求参数
 */
@Data
public class ContentAuditDTO {

    /** 是否通过: true推进下一级 / false驳回退回草稿 */
    @NotNull(message = "approved 不能为空")
    private Boolean approved;

    /** 审核意见(驳回时必填)（audit_remark） */
    private String auditRemark;

    /** 是否通过并直接发布：true 时跳过剩余审核环节，仅内部审核员/管理员可用 */
    private Boolean publishNow;
}
