package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 工作日志 */
@Data
@TableName("pm_work_log")
public class PmWorkLog {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 任务ID（task_id） */
    private Long taskId;

    /** 填写人ID（user_id） */
    private Long userId;

    /** 工作内容（content） */
    private String content;

    /** 遇到的问题（problem） */
    private String problem;

    /** 结果/产出（result） */
    private String result;

    /** 日志日期（log_date） */
    private LocalDate logDate;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
