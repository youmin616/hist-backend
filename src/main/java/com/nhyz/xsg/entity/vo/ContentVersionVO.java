package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容版本列表项视图(不含正文)
 */
@Data
public class ContentVersionVO {

    /** 版本ID（id） */
    private Long id;

    /** 内容ID（content_id） */
    private Long contentId;

    /** 版本号（version_no） */
    private Integer versionNo;

    /** 标题（title） */
    private String title;

    /** 版本备注（remark） */
    private String remark;

    /** 操作人昵称(联 sys_user) */
    private String operatorName;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
