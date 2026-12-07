package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 运维工单事件时间线。 */
@Data
@TableName("ops_ticket_event")
public class OpsTicketEvent {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 工单ID（ticket_id） */
    private Long ticketId;
    /** 事件类型：CREATE/RESPONSE/PROGRESS/SOLUTION/RESOLVE/CONFIRM/ARCHIVE（event_type） */
    private String eventType;
    /** 事件标题（title） */
    private String title;
    /** 事件说明（description） */
    private String description;
    /** 可选附件文件ID，关联sys_file（file_id） */
    private Long fileId;
    /** 操作人ID（operator_id） */
    private Long operatorId;
    /** 事件时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 操作人昵称（非数据库字段） */
    @TableField(exist = false)
    private String operatorName;
    /** 附件原始文件名（非数据库字段） */
    @TableField(exist = false)
    private String fileName;
    /** 附件访问URL（非数据库字段） */
    @TableField(exist = false)
    private String fileUrl;
}
