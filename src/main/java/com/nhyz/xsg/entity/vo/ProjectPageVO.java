package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 项目分页列表项视图(附任务与预算执行统计)
 */
@Data
public class ProjectPageVO {

    /** 主键（id） */
    private Long id;

    /** 项目名称（name） */
    private String name;

    /** 项目简介（intro） */
    private String intro;

    /** 开始日期（start_date） */
    private LocalDate startDate;

    /** 结束日期（end_date） */
    private LocalDate endDate;

    /** 项目状态: PLANNING规划中/IN_PROGRESS建设中/COMPLETED已验收（status） */
    private String status;

    /** 预算总额（budget_total） */
    private BigDecimal budgetTotal;

    /** 任务总数 */
    private Long taskTotal;

    /** 已完成任务数 */
    private Long taskDone;

    /** 预算已用合计(该项目所有预算科目 used_amount 合计) */
    private BigDecimal budgetUsedTotal;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
