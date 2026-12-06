package com.nhyz.xsg.service.business;

import com.nhyz.xsg.entity.vo.DashboardVO;
import com.nhyz.xsg.entity.vo.DateCountVO;
import com.nhyz.xsg.entity.vo.HotSectionVO;
import com.nhyz.xsg.entity.vo.HourCountVO;
import com.nhyz.xsg.entity.vo.SectionContentStatVO;
import com.nhyz.xsg.entity.vo.VisitSourceVO;

import java.util.List;
import java.util.Map;

/**
 * 统计服务接口: 后台仪表盘与访问/内容统计(基于 visit_log 等表聚合)
 */
public interface StatService {

    /**
     * 仪表盘汇总
     *
     * @return 汇总 VO(今日/累计访问、已发布内容数、资料数、捐赠人数、待审投稿/AI素材、逾期任务)
     */
    DashboardVO dashboard();

    /**
     * 按日访问趋势(补零, days 上限90)
     *
     * @param days 统计天数(<=0 时按 30 天)
     * @return 按日访问次数列表(无访问的日期补 0)
     */
    List<DateCountVO> visitTrend(int days, String startDate, String endDate);

    /**
     * 征集投稿量按日趋势(补零, days 上限90)
     *
     * @param days 统计天数, 默认30
     * @return 按日计数列表
     */
    List<DateCountVO> collectionTrend(int days, String startDate, String endDate);

    /**
     * 访客来源分析: 设备类型(微信内/移动端/PC端)与 IP 网段(前两段聚合, 内网标注)
     *
     * @return 设备与网段分布
     */
    VisitSourceVO visitSource();

    /**
     * 热门板块(按访问量倒序, 无板块编码的访问归为"首页/其它")
     *
     * @return 板块访问排行
     */
    List<HotSectionVO> hotSections();

    /**
     * 访问时段分布(24小时补零)
     *
     * @return 0-23 时各时段访问次数
     */
    List<HourCountVO> visitHours();

    /**
     * 各板块内容统计
     *
     * @return 按板块的总数/已发布/草稿数
     */
    List<SectionContentStatVO> contentStats();

    /**
     * 人工更新统计: 按操作人/按月聚合内容管理(板块内容+资料库)的更新操作数
     *
     * @return {byUser:[{userName,count}], byMonth:[{month,count}]}
     */
    Map<String, Object> updateStats(String startDate, String endDate);

    /**
     * 指定板块统计（总访问量/今日访问量/已发布内容数）
     *
     * @param sectionCode 板块编码
     * @return {totalVisit,todayVisit,contentCount}
     */
    Map<String, Object> sectionStats(String sectionCode);
}
