package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI采集运行日志列表项视图(含板块名称)
 */
@Data
public class AiCollectLogVO {

    /** 主键（id） */
    private Long id;

    /** 触发方式: MANUAL手动/SCHEDULED定时（trigger_type） */
    private String triggerType;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 抓取条数（fetched） */
    private Integer fetched;

    /** 新入库条数（inserted） */
    private Integer inserted;

    /** 重复跳过条数（duplicated） */
    private Integer duplicated;

    /** 敏感词过滤条数（filtered） */
    private Integer filtered;

    /** 耗时(毫秒)（duration_ms） */
    private Long durationMs;

    /** 执行摘要信息（message） */
    private String message;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
