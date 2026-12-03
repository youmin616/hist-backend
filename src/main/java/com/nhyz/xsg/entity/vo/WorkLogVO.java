package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 工作日志列表项视图(含任务名/填写人)
 */
@Data
public class WorkLogVO {

    /** 主键（id） */
    private Long id;

    /** 任务ID（task_id） */
    private Long taskId;

    /** 任务名称(联 pm_task) */
    private String taskName;

    /** 填写人ID（user_id） */
    private Long userId;

    /** 填写人昵称(联 sys_user) */
    private String userName;

    /** 工作内容（content） */
    private String content;

    /** 遇到的问题（problem） */
    private String problem;

    /** 结果/产出（result） */
    private String result;

    /** 日志日期（log_date） */
    private LocalDate logDate;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
