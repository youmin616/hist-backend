package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 投稿审核请求参数
 */
@Data
public class AuditDTO {

    /** 审核结果: APPROVED通过 / REJECTED驳回（status） */
    @NotBlank(message = "审核状态不能为空")
    private String status;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 捐赠人信息（donor_info） */
    private String donorInfo;

    /** 归档分类(可选): 通过时写入 lib_material 的分类, 覆盖类型映射默认值; 可选值: 图片/视频/文档/荣誉/人物/活动/大事记/案例/校庆 */
    private String category;

    /** 校庆届别；仅归档分类为校庆时使用（edition） */
    private String edition;

    /** 校庆资料类型: VIDEO/DOC/GUEST/ACTIVITY/RETURN（anniversary_type） */
    private String anniversaryType;
}
