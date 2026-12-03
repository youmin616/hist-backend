package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 纲要版本列表项视图(不含正文)
 */
@Data
public class OutlineListVO {

    /** 主键（id） */
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 文档类型(纲要/设计方向)（doc_type） */
    private String docType;

    /** 标题（title） */
    private String title;

    /** 版本号（version_no） */
    private Integer versionNo;

    /** 状态: DRAFT草稿/REVIEWING审核中/FINAL已定稿（status） */
    private String status;

    /** 备注（remark） */
    private String remark;

    /** 创建人ID（creator_id） */
    private Long creatorId;

    /** 创建人昵称(联 sys_user) */
    private String creatorName;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
