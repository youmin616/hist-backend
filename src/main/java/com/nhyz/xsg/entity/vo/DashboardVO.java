package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 仪表盘汇总返回视图
 */
@Data
public class DashboardVO {

    /** 今日访问量 */
    private Long todayVisit;

    /** 累计访问 */
    private Long totalVisit;

    /** 已发布内容 */
    private Long contentCount;

    /** 资料总量 */
    private Long materialCount;

    /** 捐赠人数 */
    private Long donorCount;

    /** 待审投稿 */
    private Long pendingSubmission;

    /** 待审AI素材 */
    private Long pendingAiMaterial;

    /** 逾期任务数 */
    private Long overdueTask;
}
