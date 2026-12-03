package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 征集活动列表项视图(含封面URL与投稿数)
 */
@Data
public class CampaignVO {

    /** 主键（id） */
    private Long id;

    /** 活动标题（title） */
    private String title;

    /** 活动说明（content） */
    private String content;

    /** 封面文件ID（cover_file_id） */
    private Long coverFileId;

    /** 封面URL(联 sys_file) */
    private String coverUrl;

    /** 开始时间（start_time） */
    private LocalDateTime startTime;

    /** 结束时间（end_time） */
    private LocalDateTime endTime;

    /** 状态: DRAFT草稿/PUBLISHED征集中/OFFLINE已下线（status） */
    private String status;

    /** 浏览次数（view_count） */
    private Integer viewCount;

    /** 投稿数(统计 col_submission) */
    private Long submissionCount;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
