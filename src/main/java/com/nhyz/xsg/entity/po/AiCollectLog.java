package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** AI采集运行日志 */
@Data
@TableName("ai_collect_log")
public class AiCollectLog {

    /** 触发方式: 手动 / 定时 */
    public static final String TRIGGER_MANUAL = "MANUAL";

    public static final String TRIGGER_SCHEDULED = "SCHEDULED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 触发方式: MANUAL手动/SCHEDULED定时（trigger_type） */
    private String triggerType;

    /** 板块编码（section_code） */
    private String sectionCode;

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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
