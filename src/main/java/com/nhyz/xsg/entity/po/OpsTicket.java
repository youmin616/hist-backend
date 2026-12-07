package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 运维工单主记录。 */
@Data
@TableName("ops_ticket")
public class OpsTicket {

    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_RESPONDED = "RESPONDED";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_PENDING_CONFIRM = "PENDING_CONFIRM";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 工单编号（ticket_no） */
    private String ticketNo;
    /** 工单标题（title） */
    private String title;
    /** 类型：FAULT故障 / CONSULT咨询 / SUGGESTION建议（ticket_type） */
    private String ticketType;
    /** 工单等级：1-4（ticket_level） */
    private Integer ticketLevel;
    /** 问题或需求描述（description） */
    private String description;
    /** 联系人（contact_name） */
    private String contactName;
    /** 联系方式（contact_phone） */
    private String contactPhone;
    /** 流程状态（status） */
    private String status;
    /** 登记时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    /** 首次响应时间（response_time） */
    private LocalDateTime responseTime;
    /** 首次方案登记时间（solution_time） */
    private LocalDateTime solutionTime;
    /** 解决提交时间（resolve_time） */
    private LocalDateTime resolveTime;
    /** 管理员确认完成时间（confirm_time） */
    private LocalDateTime confirmTime;
    /** 响应截止时间（response_deadline） */
    private LocalDateTime responseDeadline;
    /** 修复/恢复截止时间（repair_deadline） */
    private LocalDateTime repairDeadline;
    /** 方案截止时间（solution_deadline） */
    private LocalDateTime solutionDeadline;
    /** 登记人ID（creator_id） */
    private Long creatorId;
    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 登记人昵称（非数据库字段） */
    @TableField(exist = false)
    private String creatorName;
    /** 响应是否超时（非数据库字段，查询时动态计算） */
    @TableField(exist = false)
    private Boolean responseOverdue;
    /** 修复/恢复是否超时（非数据库字段，查询时动态计算） */
    @TableField(exist = false)
    private Boolean repairOverdue;
    /** 方案是否超时（非数据库字段，查询时动态计算） */
    @TableField(exist = false)
    private Boolean solutionOverdue;
    /** 是否存在任一SLA超时（非数据库字段） */
    @TableField(exist = false)
    private Boolean slaOverdue;
}
