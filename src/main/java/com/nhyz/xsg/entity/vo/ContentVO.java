package com.nhyz.xsg.entity.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容列表项视图(不含正文)
 */
@Data
public class ContentVO {

    /** 主键（id） */
    private Long id;

    /** 板块ID（section_id） */
    private Long sectionId;

    /** 板块编码(联 sec_section) */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 标题（title） */
    private String title;

    /** 内容类型: ARTICLE图文/VIDEO视频/ALBUM图集（content_type） */
    private String contentType;

    /** 封面文件ID（cover_file_id） */
    private Long coverFileId;

    /** 封面URL(联 sys_file) */
    private String coverUrl;

    /** 是否置顶: 1是 0否（is_top） */
    private Integer isTop;

    /** 发布时间（publish_time） */
    private LocalDateTime publishTime;

    /** 状态: DRAFT/REVIEW1/REVIEW2/REVIEW3/PUBLISHED/OFFLINE/ARCHIVED（status） */
    private String status;

    /** 创建人ID（creator_id） */
    private Long creatorId;

    /** 创建人昵称(联 sys_user) */
    private String creatorName;

    /** 审核人昵称(联 sys_user) */
    private String auditorName;

    /** 审核意见（audit_remark） */
    private String auditRemark;

    /** 敏感内容标记，公开接口返回时置空 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer sensitiveFlag;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    private LocalDateTime updateTime;
}
