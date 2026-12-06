package com.nhyz.xsg.controller;

import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.service.business.StatService;
import com.nhyz.xsg.entity.vo.DashboardVO;
import com.nhyz.xsg.entity.vo.DateCountVO;
import com.nhyz.xsg.entity.vo.HotSectionVO;
import com.nhyz.xsg.entity.vo.HourCountVO;
import com.nhyz.xsg.entity.vo.SectionContentStatVO;
import com.nhyz.xsg.entity.vo.VisitSourceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 数据统计报表
 */
@RestController
@RequestMapping("/stat")
@RequiredArgsConstructor
public class StatController {

    private final StatService statService;

    /**
     * 工作台核心指标总览（GET /stat/dashboard，需登录）<br>
     * 返回用户数、内容数、访问量等汇总卡片数据。
     */
    @GetMapping("/dashboard")
    public R<DashboardVO> dashboard() {
        return R.ok(statService.dashboard());
    }

    /**
     * 访问趋势（GET /stat/visit，需登录）<br>
     * 参数 days：统计最近 N 天，默认 30；返回按日期的访问量序列。
     */
    @GetMapping("/visit")
    public R<List<DateCountVO>> visitTrend(@RequestParam(defaultValue = "30") int days,
                                           @RequestParam(required = false) String startDate,
                                           @RequestParam(required = false) String endDate) {
        return R.ok(statService.visitTrend(days, startDate, endDate));
    }

    /**
     * 热门板块排行（GET /stat/visit/hot-section，需登录）<br>
     * 按访问量统计各板块热度。
     */
    /**
     * 征集投稿量按日趋势（GET /stat/collection?days=30，需登录）<br>
     * 参数 days：统计天数，默认 30、上限 90；按 col_submission.create_time 分组，补零返回。
     */
    @GetMapping("/collection")
    public R<List<DateCountVO>> collectionTrend(@RequestParam(defaultValue = "30") int days,
                                                @RequestParam(required = false) String startDate,
                                                @RequestParam(required = false) String endDate) {
        return R.ok(statService.collectionTrend(days, startDate, endDate));
    }

    @GetMapping("/visit/hot-section")
    public R<List<HotSectionVO>> hotSections() {
        return R.ok(statService.hotSections());
    }

    /**
     * 24 小时访问分布（GET /stat/visit/hour，需登录）<br>
     * 按小时聚合访问量，用于分析访问时段。
     */
    @GetMapping("/visit/hour")
    public R<List<HourCountVO>> visitHours() {
        return R.ok(statService.visitHours());
    }

    /**
     * 板块内容量统计（GET /stat/content，需登录）<br>
     * 返回各板块下的内容数量分布。
     */
    /**
     * 访客来源分析（GET /stat/visit/source，需登录）<br>
     * devices 按 User-Agent 归类(微信内/移动端/PC端)；ipSegments 按 IP 前两段聚合并标注内网，取前 10。
     */
    @GetMapping("/visit/source")
    public R<VisitSourceVO> visitSource() {
        return R.ok(statService.visitSource());
    }

    @GetMapping("/content")
    public R<List<SectionContentStatVO>> contentStats() {
        return R.ok(statService.contentStats());
    }

    /**
     * 人工更新统计（GET /stat/update-stats，需登录）<br>
     * 按操作人/按月聚合板块内容与资料库的更新操作数，返回 {byUser, byMonth}。
     */
    @GetMapping("/update-stats")
    public R<Map<String, Object>> updateStats(@RequestParam(required = false) String startDate,
                                              @RequestParam(required = false) String endDate) {
        return R.ok(statService.updateStats(startDate, endDate));
    }

    /**
     * 指定板块统计（GET /stat/section?sectionCode，需登录）<br>
     * 返回该板块的总访问量/今日访问量/已发布内容数，供板块编辑员首页差异化展示。
     */
    @GetMapping("/section")
    public R<Map<String, Object>> sectionStats(@RequestParam(required = false) String sectionCode) {
        return R.ok(statService.sectionStats(sectionCode));
    }
}
