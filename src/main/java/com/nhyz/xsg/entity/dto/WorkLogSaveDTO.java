package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 工作日志填写请求参数
 */
@Data
public class WorkLogSaveDTO {

    /** 任务ID（task_id） */
    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    /** 工作内容（content） */
    private String content;

    /** 遇到的问题（problem） */
    private String problem;

    /** 结果/产出（result） */
    private String result;

    /** 日志日期(为空默认当天)（log_date） */
    private LocalDate logDate;
}
