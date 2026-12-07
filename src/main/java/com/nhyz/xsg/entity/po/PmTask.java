package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 任务/Gantt */
@Data
@TableName("pm_task")
public class PmTask {

    /** 状态: TODO待开始 / IN_PROGRESS进行中 / DONE已完成 */
    public static final String STATUS_TODO = "TODO";

    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_DONE = "DONE";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 关联板块编码（section_code） */
    private String sectionCode;

    /** 任务名称（task_name） */
    private String taskName;

    /** 负责人ID（assignee_id） */
    private Long assigneeId;

    /** 发布人ID（publisher_id） */
    private Long publisherId;

    /** 清单项JSON([{name,weight,done,date}])（checklist_json） */
    private String checklistJson;

    /** 执行人最新执行说明（execution_note） */
    private String executionNote;

    /** 执行凭证JSON：[{fileId,name,url}]（evidence_json） */
    private String evidenceJson;

    /** 实际开始时间（started_at） */
    private LocalDateTime startedAt;

    /** 实际完成时间（completed_at） */
    private LocalDateTime completedAt;

    /** 开始日期（start_date） */
    private LocalDate startDate;

    /** 结束日期（end_date） */
    private LocalDate endDate;

    /** 进度(0-100)（progress） */
    private Integer progress;

    /** 状态: TODO待开始/IN_PROGRESS进行中/DONE已完成（status） */
    private String status;

    /** 验收标准（accept_standard） */
    private String acceptStandard;

    /** 父任务ID（parent_id） */
    private Long parentId;

    /** 排序（sort） */
    private Integer sort;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
