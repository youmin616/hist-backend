package com.nhyz.xsg.entity.vo;

import com.nhyz.xsg.entity.po.PmProject;
import lombok.Data;

/**
 * 项目总览返回视图(项目+预算统计+任务统计)
 */
@Data
public class ProjectOverviewVO {

    /** 项目信息 */
    private PmProject project;

    /** 预算统计 */
    private BudgetStatsVO budget;

    /** 任务统计 */
    private TaskStats task;

    /**
     * 任务统计
     */
    @Data
    public static class TaskStats {
        /** 任务总数 */
        private Long total;
        /** 待开始数 */
        private Long todo;
        /** 进行中数 */
        private Long inProgress;
        /** 已完成数 */
        private Long done;
        /** 已逾期数 */
        private Long overdue;
        /** 临近截止(3天内)数 */
        private Long dueSoon;
        /** 完成率(整数百分比) */
        private Integer percent;
    }
}
