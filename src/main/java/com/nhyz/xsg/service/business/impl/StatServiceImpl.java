package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.entity.po.ColSubmission;
import com.nhyz.xsg.entity.po.LibMaterial;
import com.nhyz.xsg.mapper.ColSubmissionMapper;
import com.nhyz.xsg.mapper.LibMaterialMapper;
import com.nhyz.xsg.entity.po.PmTask;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.PmTaskMapper;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.entity.po.VisitLog;
import com.nhyz.xsg.mapper.VisitLogMapper;
import com.nhyz.xsg.entity.po.SecContent;
import com.nhyz.xsg.mapper.SecContentMapper;
import com.nhyz.xsg.service.business.StatService;
import com.nhyz.xsg.entity.vo.DashboardVO;
import com.nhyz.xsg.entity.vo.DateCountVO;
import com.nhyz.xsg.entity.vo.HotSectionVO;
import com.nhyz.xsg.entity.vo.HourCountVO;
import com.nhyz.xsg.entity.vo.SectionContentStatVO;
import com.nhyz.xsg.entity.vo.VisitSourceVO;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.mapper.SysOperationLogMapper;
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
 * <p>聚合类查询统一用 QueryWrapper.select(...).groupBy(...) 走 selectMaps,
 * 结果先收进 Map 再在内存按时间轴/板块补零, 保证前端图表序列连续不断点</p>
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
        vo.setTodayVisit(visitLogMapper.selectCount(new LambdaQueryWrapper<VisitLog>()
                .eq(VisitLog::getVisitDate, LocalDate.now())));
        vo.setTotalVisit(visitLogMapper.selectCount(null));
        vo.setContentCount(contentMapper.selectCount(new LambdaQueryWrapper<SecContent>()
                .eq(SecContent::getStatus, SecContent.STATUS_PUBLISHED)));
        vo.setMaterialCount(libMaterialMapper.selectCount(null));
        // 捐赠人数: 审核通过且非匿名, 姓名去重(同一人多次捐赠只算一次)
        List<ColSubmission> approved = submissionMapper.selectList(new LambdaQueryWrapper<ColSubmission>()
                .eq(ColSubmission::getStatus, ColSubmission.STATUS_APPROVED)
                .eq(ColSubmission::getIsAnonymous, 0));
        vo.setDonorCount(approved.stream()
                .map(ColSubmission::getContributorName)
                .filter(StringUtils::hasText)
                .distinct().count());
        vo.setPendingSubmission(submissionMapper.selectCount(new LambdaQueryWrapper<ColSubmission>()
                .eq(ColSubmission::getStatus, ColSubmission.STATUS_PENDING)));
        vo.setPendingAiMaterial(aiMaterialMapper.selectCount(new LambdaQueryWrapper<AiMaterial>()
                .eq(AiMaterial::getStatus, AiMaterial.STATUS_PENDING)));
        vo.setOverdueTask(taskMapper.selectCount(new LambdaQueryWrapper<PmTask>()
                .ne(PmTask::getStatus, PmTask.STATUS_DONE)
                .lt(PmTask::getEndDate, LocalDate.now())));
        return vo;
    }

    @Override
    public List<DateCountVO> visitTrend(int days, String startDate, String endDate) {
        // 支持指定起止日期; 未指定时按最近 N 天(默认 30, 上限 90)
        LocalDate start = StringUtils.hasText(startDate) ? LocalDate.parse(startDate)
                : LocalDate.now().minusDays(Math.min(days <= 0 ? 30 : days, 90) - 1L);
        LocalDate end = StringUtils.hasText(endDate) ? LocalDate.parse(endDate) : LocalDate.now();
        int span = (int) (end.toEpochDay() - start.toEpochDay()) + 1;

        // 按 visit_date 分组计数; 数据库返回类型可能是 java.sql.Date 或字符串, 统一转 LocalDate
        Map<LocalDate, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : visitLogMapper.selectMaps(new QueryWrapper<VisitLog>()
                .select("visit_date AS visitDate", "COUNT(*) AS count")
                .ge("visit_date", start)
                .le("visit_date", end)
                .groupBy("visit_date"))) {
            Object dateObj = row.get("visitDate");
            LocalDate date = dateObj instanceof java.sql.Date sqlDate
                    ? sqlDate.toLocalDate() : LocalDate.parse(dateObj.toString());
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
        LocalDate start = StringUtils.hasText(startDate) ? LocalDate.parse(startDate)
                : (days <= 0 ? LocalDate.of(1970, 1, 1) : LocalDate.now().minusDays(Math.min(days, 90) - 1L));
        LocalDate end = StringUtils.hasText(endDate) ? LocalDate.parse(endDate) : LocalDate.now();
        int span = (int) (end.toEpochDay() - start.toEpochDay()) + 1;

        // 按投稿创建日期分组计数(col_submission 逻辑删除由 MP 自动过滤)
        Map<LocalDate, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : submissionMapper.selectMaps(new QueryWrapper<ColSubmission>()
                .select("DATE(create_time) AS day", "COUNT(*) AS count")
                .ge("create_time", start.atStartOfDay())
                .lt("create_time", end.plusDays(1).atStartOfDay())
                .groupBy("DATE(create_time)"))) {
            Object dayObj = row.get("day");
            LocalDate date = dayObj instanceof java.sql.Date sqlDate
                    ? sqlDate.toLocalDate() : LocalDate.parse(dayObj.toString());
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
        List<Map<String, Object>> rows = visitLogMapper.selectMaps(new QueryWrapper<VisitLog>()
                .select("COALESCE(NULLIF(section_code, ''), 'HOME') AS sectionCode", "COUNT(*) AS count")
                .groupBy("COALESCE(NULLIF(section_code, ''), 'HOME')")
                .orderByDesc("count"));
        List<String> codes = rows.stream()
                .map(r -> (String) r.get("sectionCode"))
                .filter(StringUtils::hasText).distinct().toList();
        Map<String, SecSection> sectionMap = codes.isEmpty() ? Map.of()
                : sectionMapper.selectList(new LambdaQueryWrapper<SecSection>().in(SecSection::getCode, codes))
                        .stream().collect(Collectors.toMap(SecSection::getCode, Function.identity()));
        return rows.stream().map(row -> {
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
        }).toList();
    }

    @Override
    public List<HourCountVO> visitHours() {
        // 用 MySQL HOUR() 按小时分组
        Map<Integer, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : visitLogMapper.selectMaps(new QueryWrapper<VisitLog>()
                .select("HOUR(create_time) AS hour", "COUNT(*) AS count")
                .groupBy("HOUR(create_time)"))) {
            countMap.put(((Number) row.get("hour")).intValue(), ((Number) row.get("count")).longValue());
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
        List<VisitLog> logs = visitLogMapper.selectList(new LambdaQueryWrapper<VisitLog>()
                .orderByDesc(VisitLog::getId));

        // 设备归类: MicroMessenger 优先判微信内, 其次移动设备关键字, 其余 PC 端
        Map<String, Long> deviceMap = new java.util.LinkedHashMap<>();
        // IP 网段: 前两段聚合; 内网段标注, 本机回环单独归并
        Map<String, Long> segmentMap = new java.util.LinkedHashMap<>();
        for (VisitLog log : logs) {
            String ua = log.getUserAgent() == null ? "" : log.getUserAgent();
            String device;
            if (ua.contains("MicroMessenger")) {
                device = "微信内";
            } else if (ua.contains("Mobile") || ua.contains("Android")
                    || ua.contains("iPhone") || ua.contains("iPad")) {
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
                boolean internal = ip.startsWith("10.") || ip.startsWith("192.168.")
                        || ip.startsWith("127.") || ip.startsWith("0:0:0");
                segment = prefix + ".*" + (internal ? "(内网)" : "");
            }
            segmentMap.merge(segment, 1L, Long::sum);
        }

        vo.setDevices(deviceMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new VisitSourceVO.DeviceItem(e.getKey(), e.getValue())).toList());
        // 网段按访问量降序取前 10
        vo.setIpSegments(segmentMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> new VisitSourceVO.IpSegmentItem(e.getKey(), e.getValue())).toList());
        return vo;
    }

    @Override
    public List<SectionContentStatVO> contentStats() {
        List<SecSection> sections = sectionMapper.selectList(
                new LambdaQueryWrapper<SecSection>().orderByAsc(SecSection::getSort));
        // 按板块+状态分组计数, key 为 "sectionId|status", 便于后面按板块拆解
        Map<String, Long> countMap = new HashMap<>();
        for (Map<String, Object> row : contentMapper.selectMaps(new QueryWrapper<SecContent>()
                .select("section_id AS sectionId", "status AS status", "COUNT(*) AS count")
                .groupBy("section_id", "status"))) {
            String key = row.get("sectionId") + "|" + row.get("status");
            countMap.put(key, ((Number) row.get("count")).longValue());
        }
        return sections.stream().map(section -> {
            SectionContentStatVO vo = new SectionContentStatVO();
            vo.setSectionCode(section.getCode());
            vo.setSectionName(section.getName());
            long published = countMap.getOrDefault(section.getId() + "|" + SecContent.STATUS_PUBLISHED, 0L);
            long draft = countMap.getOrDefault(section.getId() + "|" + SecContent.STATUS_DRAFT, 0L);
            long total = countMap.entrySet().stream()
                    .filter(e -> e.getKey().startsWith(section.getId() + "|"))
                    .mapToLong(Map.Entry::getValue).sum();
            vo.setTotal(total);
            vo.setPublished(published);
            vo.setDraft(draft);
            return vo;
        }).toList();
    }

    @Override
    public Map<String, Object> sectionStats(String sectionCode) {
        Map<String, Object> result = new HashMap<>();
        boolean all = !StringUtils.hasText(sectionCode);
        result.put("totalVisit", visitLogMapper.selectCount(new LambdaQueryWrapper<VisitLog>()
                .eq(!all, VisitLog::getSectionCode, sectionCode)));
        result.put("todayVisit", visitLogMapper.selectCount(new LambdaQueryWrapper<VisitLog>()
                .eq(!all, VisitLog::getSectionCode, sectionCode)
                .eq(VisitLog::getVisitDate, LocalDate.now())));
        SecSection section = all ? null : sectionMapper.selectOne(
                new LambdaQueryWrapper<SecSection>().eq(SecSection::getCode, sectionCode));
        result.put("contentCount", contentMapper.selectCount(new LambdaQueryWrapper<SecContent>()
                .eq(SecContent::getStatus, SecContent.STATUS_PUBLISHED)
                .eq(section != null, SecContent::getSectionId, section.getId())));
        return result;
    }


    @Override
    public Map<String, Object> updateStats(String startDate, String endDate) {
        // 人工更新统计: 板块内容(/sec/content)与资料库(/lib/material)的操作日志聚合, 支持起止日期过滤
        java.time.LocalDateTime startTime = StringUtils.hasText(startDate)
                ? java.time.LocalDate.parse(startDate).atStartOfDay() : java.time.LocalDateTime.of(1970, 1, 1, 0, 0);
        java.time.LocalDateTime endTime = StringUtils.hasText(endDate)
                ? java.time.LocalDate.parse(endDate).plusDays(1).atStartOfDay() : java.time.LocalDateTime.now().plusDays(1);
        List<Map<String, Object>> userRows = operationLogMapper.selectMaps(new QueryWrapper<SysOperationLog>()
                .select("IFNULL(username,'系统') AS userName", "COUNT(*) AS count")
                .and(w -> w.like("request_url", "/sec/content").or().like("request_url", "/lib/material"))
                .ge("create_time", startTime).lt("create_time", endTime)
                .groupBy("IFNULL(username,'系统')")
                .orderByDesc("count"));
        List<Map<String, Object>> monthRows = operationLogMapper.selectMaps(new QueryWrapper<SysOperationLog>()
                .select("DATE_FORMAT(create_time,'%Y-%m') AS month", "COUNT(*) AS count")
                .and(w -> w.like("request_url", "/sec/content").or().like("request_url", "/lib/material"))
                .ge("create_time", startTime).lt("create_time", endTime)
                .groupBy("DATE_FORMAT(create_time,'%Y-%m')")
                .orderByAsc("month"));
        return Map.of("byUser", userRows, "byMonth", monthRows);
    }
}
