package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 方案设计过程事件：版本、审核、评审和附件操作的可追溯台账。 */
@Data
@TableName("pm_outline_event")
public class PmOutlineEvent {
    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 纲要版本ID（outline_id） */
    private Long outlineId;
    /** 项目ID（project_id） */
    private Long projectId;
    /** 事件类型（event_type） */
    private String eventType;
    /** 事件标题（title） */
    private String title;
    /** 事件详情（description） */
    private String description;
    /** 操作人ID（operator_id） */
    private Long operatorId;
    /** 操作时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /** 操作人昵称（非数据库字段） */
    @TableField(exist = false)
    private String operatorName;
}
