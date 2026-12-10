package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.ColSubmission;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.po.VisitLog;
import com.nhyz.xsg.entity.vo.DashboardVO;
import com.nhyz.xsg.entity.vo.DateCountVO;
import com.nhyz.xsg.entity.vo.HotSectionVO;
import com.nhyz.xsg.entity.vo.HourCountVO;
import com.nhyz.xsg.entity.vo.SectionContentStatVO;
import com.nhyz.xsg.entity.vo.VisitSourceVO;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.mapper.SysOperationLogMapper;
import com.nhyz.xsg.mapper.VisitLogMapper;
import com.nhyz.xsg.service.business.StatService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 统计服务实现
 *
 * <p>聚合类查询统一由 Mapper XML 执行，结果先收进 Map 再在内存按时间轴/板块补零，保证前端图表序列连续不断点
 */
@Service
@RequiredArgsConstructor
public class StatServiceImpl implements StatService {

    private final VisitLogMapper visitLogMapper;
    private final SysOperationLogMapper operationLogMapper;
    private final SecContentMapper contentMapper;
    private final SecSectionMapper sectionMapper;
    private final LibMaterialMapper libMaterialMapper;
    private final ColSubmissionMapper submissionMapper;
    private final AiMaterialMapper aiMaterialMapper;
    private final PmTaskMapper taskMapper;

    @Override
    public DashboardVO dashboard() {
        DashboardVO vo = new DashboardVO();
        vo.setTodayVisit(visitLogMapper.countByVisitDate(LocalDate.now()));
        vo.setTotalVisit(visitLogMapper.selectCount(null));
        vo.setContentCount(contentMapper.countPublished());
        vo.setMaterialCount(libMaterialMapper.selectCount(null));
        // 捐赠人数: 审核通过且非匿名, 姓名去重(同一人多次捐赠只算一次)
        vo.setDonorCount(submissionMapper.countDonors());
        vo.setPendingSubmission(submissionMapper.countByStatus(ColSubmission.STATUS_PENDING));
        vo.setPendingAiMaterial(aiMaterialMapper.countByStatus(AiMaterial.STATUS_PENDING));
        vo.setOverdueTask(taskMapper.countOverdue(PmTask.STATUS_DONE, LocalDate.now()));
        return vo;
    }

    @Override
    public List<DateCountVO> visitTrend(int days, String startDate, String endDate) {
        // 支持指定起止日期; 未指定时按最近 N 天(默认 30, 上限 90)
        LocalDate start =
                StringUtils.hasText(startDate)
                        ? LocalDate.parse(startDate)
                        : LocalDate.now().minusDays(Math.min(days <= 0 ? 30 : days, 90) - 1L);
        LocalDate end = StringUtils.hasText(endDate) ? LocalDate.parse(endDate) : LocalDate.now();
        int span = (int) (end.toEpochDay() - start.toEpochDay()) + 1;

        // 按 visit_date 分组计数; 数据库返回类型可能是 java.sql.Date 或字符串, 统一转 LocalDate
        Map<LocalDate, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : visitLogMapper.selectVisitTrend(start, end)) {
            Object dateObj = row.get("visitDate");
            if (dateObj == null) {
                dateObj = row.get("visitdate");
            }
            // 历史空日期不参与趋势聚合，旧库小写别名也做兼容。
            if (dateObj == null) {
                continue;
            }
            LocalDate date =
                    dateObj instanceof java.sql.Date sqlDate
                            ? sqlDate.toLocalDate()
                            : LocalDate.parse(dateObj.toString());
            countMap.put(date, ((Number) row.get("count")).longValue());
        }
        // 补零: SQL 只返回有访问的日期, 这里按连续日期轴补齐 0, 保证折线图不断点
        List<DateCountVO> result = new ArrayList<>();
        for (int i = 0; i < span; i++) {
            LocalDate date = start.plusDays(i);
            result.add(new DateCountVO(date.toString(), countMap.getOrDefault(date, 0L)));
        }
        return result;
    }

    @Override
    public List<DateCountVO> collectionTrend(int days, String startDate, String endDate) {
        LocalDate start =
                StringUtils.hasText(startDate)
                        ? LocalDate.parse(startDate)
                        : (days <= 0
                                ? LocalDate.of(1970, 1, 1)
                                : LocalDate.now().minusDays(Math.min(days, 90) - 1L));
        LocalDate end = StringUtils.hasText(endDate) ? LocalDate.parse(endDate) : LocalDate.now();
        int span = (int) (end.toEpochDay() - start.toEpochDay()) + 1;

        // 按投稿创建日期分组计数, XML 显式过滤逻辑删除数据
        Map<LocalDate, Long> countMap = new HashMap<>();
        for (Map<String, Object> row :
                submissionMapper.selectCollectionTrend(
                        start.atStartOfDay(), end.plusDays(1).atStartOfDay())) {
            Object dayObj = row.get("day");
            if (dayObj == null) {
                continue;
            }
            LocalDate date =
                    dayObj instanceof java.sql.Date sqlDate
                            ? sqlDate.toLocalDate()
                            : LocalDate.parse(dayObj.toString());
            countMap.put(date, ((Number) row.get("count")).longValue());
        }
        // 补零: 无投稿的日期也返回 0, 保证前端折线连续
        List<DateCountVO> result = new ArrayList<>();
        for (int i = 0; i < span; i++) {
            LocalDate date = start.plusDays(i);
            result.add(new DateCountVO(date.toString(), countMap.getOrDefault(date, 0L)));
        }
        return result;
    }

    @Override
    public List<HotSectionVO> hotSections() {
        // 空串/NULL 板块编码归为 HOME(首页/其它), 在 SQL 层归一再分组
        List<Map<String, Object>> rows = visitLogMapper.selectHotSections();
        List<String> codes =
                rows.stream()
                        .map(r -> (String) r.get("sectionCode"))
                        .filter(StringUtils::hasText)
                        .distinct()
                        .toList();
        Map<String, SecSection> sectionMap =
                codes.isEmpty()
                        ? Map.of()
                        : sectionMapper.selectByCodes(codes).stream()
                                .collect(
                                        Collectors.toMap(SecSection::getCode, Function.identity()));
        return rows.stream()
                .map(
                        row -> {
                            HotSectionVO vo = new HotSectionVO();
                            String code = (String) row.get("sectionCode");
                            if (!StringUtils.hasText(code) || "HOME".equals(code)) {
                                vo.setSectionCode("HOME");
                                vo.setSectionName("首页/其它");
                            } else {
                                vo.setSectionCode(code);
                                SecSection section = sectionMap.get(code);
                                vo.setSectionName(section != null ? section.getName() : code);
                            }
                            vo.setCount(((Number) row.get("count")).longValue());
                            return vo;
                        })
                .toList();
    }

    @Override
    public List<HourCountVO> visitHours() {
        // 用 EXTRACT(HOUR FROM ...) 按小时分组
        Map<Integer, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : visitLogMapper.selectVisitHours()) {
            countMap.put(
                    ((Number) row.get("hour")).intValue(), ((Number) row.get("count")).longValue());
        }
        // 24 小时补零: 无访问的时段补 0
        List<HourCountVO> result = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            result.add(new HourCountVO(hour, countMap.getOrDefault(hour, 0L)));
        }
        return result;
    }

    @Override
    public VisitSourceVO visitSource() {
        VisitSourceVO vo = new VisitSourceVO();
        List<VisitLog> logs = visitLogMapper.selectAllOrderByIdDesc();

        // 设备归类: MicroMessenger 优先判微信内, 其次移动设备关键字, 其余 PC 端
        Map<String, Long> deviceMap = new java.util.LinkedHashMap<>();
        // IP 网段: 前两段聚合; 内网段标注, 本机回环单独归并
        Map<String, Long> segmentMap = new java.util.LinkedHashMap<>();
        for (VisitLog log : logs) {
            String ua = log.getUserAgent() == null ? "" : log.getUserAgent();
            String device;
            if (ua.contains("MicroMessenger")) {
                device = "微信内";
            } else if (ua.contains("Mobile")
                    || ua.contains("Android")
                    || ua.contains("iPhone")
                    || ua.contains("iPad")) {
                device = "移动端";
            } else {
                device = "PC端";
            }
            deviceMap.merge(device, 1L, Long::sum);

            String ip = log.getIp() == null ? "" : log.getIp().trim();
            String segment;
            if (ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1")) {
                segment = "127.0.0.1(本机)";
            } else {
                String[] parts = ip.split("\\.");
                String prefix = parts.length >= 2 ? parts[0] + "." + parts[1] : ip;
                boolean internal =
                        ip.startsWith("10.")
                                || ip.startsWith("192.168.")
                                || ip.startsWith("127.")
                                || ip.startsWith("0:0:0");
                segment = prefix + ".*" + (internal ? "(内网)" : "");
            }
            segmentMap.merge(segment, 1L, Long::sum);
        }

        vo.setDevices(
                deviceMap.entrySet().stream()
                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                        .map(e -> new VisitSourceVO.DeviceItem(e.getKey(), e.getValue()))
                        .toList());
        // 网段按访问量降序取前 10
        vo.setIpSegments(
                segmentMap.entrySet().stream()
                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                        .limit(10)
                        .map(e -> new VisitSourceVO.IpSegmentItem(e.getKey(), e.getValue()))
                        .toList());
        return vo;
    }

    @Override
    public List<SectionContentStatVO> contentStats() {
        List<SecSection> sections = sectionMapper.selectAllOrderBySort();
        // 按板块+状态分组计数, key 为 "sectionId|status", 便于后面按板块拆解
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : contentMapper.selectContentStatusCounts()) {
            String key = row.get("sectionId") + "|" + row.get("status");
            countMap.put(key, ((Number) row.get("count")).longValue());
        }
        return sections.stream()
                .map(
                        section -> {
                            SectionContentStatVO vo = new SectionContentStatVO();
                            vo.setSectionCode(section.getCode());
                            vo.setSectionName(section.getName());
                            long published =
                                    countMap.getOrDefault(
                                            section.getId() + "|" + SecContent.STATUS_PUBLISHED,
                                            0L);
                            long draft =
                                    countMap.getOrDefault(
                                            section.getId() + "|" + SecContent.STATUS_DRAFT, 0L);
                            long total =
                                    countMap.entrySet().stream()
                                            .filter(
                                                    e ->
                                                            e.getKey()
                                                                    .startsWith(
                                                                            section.getId() + "|"))
                                            .mapToLong(Map.Entry::getValue)
                                            .sum();
                            vo.setTotal(total);
                            vo.setPublished(published);
                            vo.setDraft(draft);
                            return vo;
                        })
                .toList();
    }

    @Override
    public Map<String, Object> sectionStats(String sectionCode) {
        Map<String, Object> result = new HashMap<>();
        boolean all = !StringUtils.hasText(sectionCode);
        result.put("totalVisit", visitLogMapper.countBySectionCodeAndVisitDate(sectionCode, null));
        result.put(
                "todayVisit",
                visitLogMapper.countBySectionCodeAndVisitDate(sectionCode, LocalDate.now()));
        SecSection section = all ? null : sectionMapper.selectByCode(sectionCode);
        result.put(
                "contentCount",
                contentMapper.countPublishedBySectionId(section == null ? null : section.getId()));
        return result;
    }

    @Override
    public Map<String, Object> updateStats(String startDate, String endDate) {
        // 人工更新统计: 板块内容(/sec/content)与资料库(/lib/material)的操作日志聚合, 支持起止日期过滤
        java.time.LocalDateTime startTime =
                StringUtils.hasText(startDate)
                        ? java.time.LocalDate.parse(startDate).atStartOfDay()
                        : java.time.LocalDateTime.of(1970, 1, 1, 0, 0);
        java.time.LocalDateTime endTime =
                StringUtils.hasText(endDate)
                        ? java.time.LocalDate.parse(endDate).plusDays(1).atStartOfDay()
                        : java.time.LocalDateTime.now().plusDays(1);
        List<Map<String, Object>> userRows =
                operationLogMapper.selectUpdateStatsByUser(startTime, endTime);
        List<Map<String, Object>> monthRows =
                operationLogMapper.selectUpdateStatsByMonth(startTime, endTime);
        return Map.of("byUser", userRows, "byMonth", monthRows);
    }
}
