package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 任务列表项视图(含负责人姓名)
 */
@Data
public class TaskVO {

    /** 主键（id） */
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 项目名称(跨项目汇总时回填, 联 pm_project) */
    private String projectName;

    /** 关联板块编码（section_code） */
    private String sectionCode;

    /** 任务名称（task_name） */
    private String taskName;

    /** 负责人ID（assignee_id） */
    private Long assigneeId;

    /** 负责人昵称(联 sys_user) */
    private String assigneeName;

    /** 发布人ID（publisher_id），用于前端区分执行视图与发布视图 */
    private Long publisherId;

    /** 发布人昵称(联 sys_user) */
    private String publisherName;

    /** 任务清单JSON：[{name,weight,done,date}]，执行人勾选后由后端计算进度 */
    private String checklistJson;

    /** 最新执行说明（execution_note） */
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

    /** 排序（sort） */
    private Integer sort;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
