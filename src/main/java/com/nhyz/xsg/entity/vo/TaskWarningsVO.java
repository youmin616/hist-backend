package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.util.List;

/**
 * 任务预警返回视图
 */
@Data
public class TaskWarningsVO {

    /** 已逾期(未完成且截止日期已过) */
    private List<TaskVO> overdue;

    /** 临近截止(未完成且今天<=截止<=今天+3天) */
    private List<TaskVO> dueSoon;

    /** 待开始任务数 */
    private Long todoCount;

    /** 进行中任务数 */
    private Long doingCount;
}
