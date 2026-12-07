package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.AiCollectLog;
import com.nhyz.xsg.entity.po.AiKeyword;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.entity.vo.AiCollectLogVO;
import com.nhyz.xsg.entity.vo.CollectResultVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.AiCollectLogMapper;
import com.nhyz.xsg.mapper.AiKeywordMapper;
import com.nhyz.xsg.mapper.AiMaterialMapper;
import com.nhyz.xsg.mapper.AiSourceMapper;
import com.nhyz.xsg.service.business.AiCollectService;
import com.nhyz.xsg.service.business.NerExtractService;
import com.nhyz.xsg.service.business.SensitiveContentService;
import com.nhyz.xsg.service.entity.AiMaterialService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

/**
 * AI 采集引擎实现: RSS 解析 + HTML 列表页采集 + AI 处理管道 + 运行日志
 *
 * <p>管道: 关键词匹配 → 敏感词标记 → 智能分类 → AI 摘要 → 标签提取 → 相似去重 → 入库; 敏感内容保留为 PENDING 待人工复核;
 * 抓取失败的来源不中断整体流程并返回真实原因; 未配置来源时仅返回空结果，不生成演示史料
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiCollectServiceImpl implements AiCollectService {

    /** 停用词(标签提取时过滤) */
    private static final List<String> STOP_WORDS =
            List.of(
                    "的", "了", "在", "和", "与", "是", "我", "你", "他", "们", "为", "以", "及", "等", "将", "对",
                    "关于");

    /** RSS 每源最多抓取条数 */
    private static final int MAX_PER_SOURCE = 20;
    /** HTML 列表页每源最多抓取条数 */
    private static final int MAX_HTML_PER_SOURCE = 30;
    /** 每个网页最多 OCR 的图片/PDF 数，避免页面图标等无效图片拖慢任务 */
    private static final int MAX_MEDIA_PER_PAGE = 5;
    /** 相似去重比对的历史条数 */
    private static final int SIMILAR_CHECK_LIMIT = 200;
    /** 相似度阈值(字符 bigram Jaccard) */
    private static final double SIMILAR_THRESHOLD = 0.8;

    private static final int TIMEOUT_MS = 5000;

    /** a 标签提取(href 与 innerText) */
    private static final Pattern ANCHOR_PATTERN =
            Pattern.compile(
                    "<a\\s+[^>]*href=[\"']([^\"']+)[\"'][^>]*>(.*?)</a>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    /** 网页中的图片地址（src/data-src，兼容懒加载） */
    private static final Pattern IMAGE_PATTERN =
            Pattern.compile(
                    "<img\\s+[^>]*(?:src|data-src)=[\"']([^\"']+)[\"'][^>]*>",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    /** HTML 标签剔除 */
    private static final Pattern TAG_PATTERN = Pattern.compile("<[^>]+>");
    /** charset 声明检测 */
    private static final Pattern CHARSET_PATTERN =
            Pattern.compile("charset=[\"']?([a-zA-Z0-9_-]+)", Pattern.CASE_INSENSITIVE);
    /** 空白/标点剔除(标题归一化用) */
    private static final Pattern NORMALIZE_PATTERN = Pattern.compile("[\\s\\p{Punct}]+");
    /** 连续中文词提取 */
    private static final Pattern CJK_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]{2,}");

    private final AiKeywordMapper keywordMapper;
    private final AiSourceMapper sourceMapper;
    private final AiMaterialMapper materialMapper;
    private final AiMaterialService materialService;
    private final NerExtractService nerExtractService;
    private final AiCollectLogMapper collectLogMapper;
    private final com.nhyz.xsg.service.business.OcrService ocrService;
    private final SensitiveContentService sensitiveContentService;

    /** 候选条目 */
    private record Candidate(String title, String link, String description, String sourceName) {}

    @Override
    public CollectResultVO collect(String sectionCode, String triggerType) {
        long start = System.currentTimeMillis();
        CollectResultVO result = new CollectResultVO();
        result.setFetched(0);
        result.setInserted(0);
        result.setDuplicated(0);
        result.setFiltered(0);

        // 全系统启用词库按板块分组(关键词匹配与智能分类共用)
        Map<String, List<String>> sectionKeywords =
                keywordMapper.selectEnabled().stream()
                        .collect(
                                Collectors.groupingBy(
                                        AiKeyword::getSectionCode,
                                        LinkedHashMap::new,
                                        Collectors.mapping(
                                                AiKeyword::getKeyword, Collectors.toList())));
        // 全部板块探查(ALL): 合并全部板块词库做匹配; 指定板块则用该板块词库
        boolean allSections =
                !StringUtils.hasText(sectionCode) || "ALL".equalsIgnoreCase(sectionCode);
        List<String> keywords =
                allSections
                        ? sectionKeywords.values().stream()
                                .flatMap(List::stream)
                                .distinct()
                                .toList()
                        : sectionKeywords.getOrDefault(sectionCode, List.of());

        // 来源选择: 指定板块 = 该板块来源 + 全部板块(ALL)来源; 全部探查 = 所有启用来源
        List<AiSource> sources = sourceMapper.selectEnabledForCollect(sectionCode, allSections);

        // 1. 抓取：单个来源失败不中断其他来源，同时保留可读错误供页面展示。
        List<Candidate> candidates = new ArrayList<>();
        List<String> failures = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        for (AiSource source : sources) {
            try {
                List<Candidate> items = fetchSource(source);
                candidates.addAll(items);
                successCount++;
            } catch (Exception e) {
                failCount++;
                String reason =
                        e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                failures.add(source.getSourceName() + "：" + reason);
                log.warn(
                        "AI采集来源失败[{} {}]: {}",
                        source.getSourceName(),
                        source.getSourceUrl(),
                        reason);
            }
        }
        // 未配置来源时返回真实空结果，不生成任何演示文章或虚构史料。
        result.setFetched(candidates.size());
        result.setSourceCount(sources.size());
        result.setSourceSucceeded(successCount);
        result.setSourceFailed(failCount);

        // 相似去重用的历史素材(全量标题做归一化精确比对, 最近200条做相似度比对)
        List<AiMaterial> history = materialMapper.selectAllOrderByIdDesc();
        Map<String, String> normalizedTitles =
                history.stream()
                        .collect(
                                Collectors.toMap(
                                        AiMaterial::getTitle,
                                        m -> normalize(m.getTitle()),
                                        (a, b) -> a));
        List<String> recentTitles =
                history.stream().limit(SIMILAR_CHECK_LIMIT).map(AiMaterial::getTitle).toList();

        // 3. AI 处理管道
        for (Candidate candidate : candidates) {
            String text = candidate.title() + " " + candidate.description();
            // 时效筛选只用于明确指定的办学成果采集；历史文献中的旧年份不能因此被误删。
            Integer year = extractYear(text);
            if ("ACHIEVEMENT".equals(sectionCode)
                    && year != null
                    && year < java.time.Year.now().getValue() - 3) {
                result.setFiltered(result.getFiltered() + 1);
                continue;
            }
            // OCR 资料按标题与识别正文共同匹配关键词，而不是只看图片文件名。
            List<String> matched = keywords.stream().filter(text::contains).toList();
            if (!keywords.isEmpty() && matched.isEmpty()) {
                // 未命中板块词库: 计入 filtered(关键词筛除), 便于日志体现定向筛选效果
                result.setFiltered(result.getFiltered() + 1);
                continue;
            }
            // 3.2 统一敏感词扫描: 不再直接丢弃，入库后保持 PENDING 并提示人工复核
            SensitiveContentService.ScanResult sensitiveScan =
                    sensitiveContentService.scan(candidate.title(), candidate.description());
            // 智能分类同样使用 OCR 正文，使扫描件能够按真实内容归入相应板块。
            String assignedSection =
                    classify(text, sectionKeywords, allSections ? "CULTURE" : sectionCode);
            List<String> basisTags =
                    sectionKeywords.getOrDefault(assignedSection, List.of()).stream()
                            .filter(text::contains)
                            .toList();
            // 3.4 AI 摘要: 有描述按标点分句优先取含关键词句, 无描述用标题生成一句话
            String summary =
                    makeSummary(
                            candidate.title(),
                            candidate.description(),
                            candidate.sourceName(),
                            basisTags);
            // 3.5 标签提取: 命中关键词 + 标题高频中文词(2~4字, 过滤停用词), 逗号拼接
            String aiTags = buildTags(candidate.title(), basisTags);
            // 年份标签: 有时效信息时附加(便于按年份归档筛选)
            if (year != null) {
                aiTags = year + "年," + aiTags;
            }
            // 3.6 相似去重: 归一化标题精确比对全量 + 最近200条 bigram Jaccard>0.8 判重
            String normalized = normalize(candidate.title());
            if (normalizedTitles.containsValue(normalized)
                    || recentTitles.stream()
                            .anyMatch(
                                    t ->
                                            bigramJaccard(normalize(t), normalized)
                                                    > SIMILAR_THRESHOLD)) {
                result.setDuplicated(result.getDuplicated() + 1);
                continue;
            }
            // 3.7 入库: 状态 PENDING 待人工审核后才可能转入资料库
            AiMaterial material = new AiMaterial();
            material.setSectionCode(assignedSection);
            material.setTitle(candidate.title());
            material.setSummary(summary);
            material.setSourceUrl(candidate.link());
            material.setSourceName(candidate.sourceName());
            material.setContent(candidate.description());
            material.setAiTags(aiTags);
            // NER 结构化线索提取: 人物/事件/年份, 辅助检索与归档
            material.setPersons(String.join(",", nerExtractService.extractPersons(text)));
            material.setEvents(String.join(",", nerExtractService.extractEvents(text)));
            material.setYears(
                    String.join(
                            ",",
                            nerExtractService.extractYears(text).stream()
                                    .map(String::valueOf)
                                    .toList()));
            material.setStatus(AiMaterial.STATUS_PENDING);
            if (sensitiveScan.hit()) {
                material.setAuditRemark(
                        "敏感词命中：" + String.join(",", sensitiveScan.hitWords()) + "，请人工复核");
            }
            material.setCollectedAt(LocalDateTime.now());
            materialService.autoAssign(material);
            materialMapper.insert(material);
            result.setInserted(result.getInserted() + 1);
            // 同步加入比对池, 防止本次采集内的自重复
            normalizedTitles.put(candidate.title(), normalized);
        }

        // 4. 运行日志和页面结果使用同一真实摘要，失败来源不再被“运行成功”提示掩盖。
        String summary;
        if (sources.isEmpty()) {
            summary = "当前板块没有启用的采集来源，请先在“采集来源”中添加并启用网址";
        } else {
            summary =
                    String.format(
                            "来源%d个，成功%d个，失败%d个；抓取%d条，新增%d条，去重%d条，过滤%d条",
                            sources.size(),
                            successCount,
                            failCount,
                            result.getFetched(),
                            result.getInserted(),
                            result.getDuplicated(),
                            result.getFiltered());
            if (!failures.isEmpty()) {
                summary += "；失败详情：" + String.join("；", failures.stream().limit(3).toList());
            }
        }
        result.setMessage(summary);
        AiCollectLog collectLog = new AiCollectLog();
        collectLog.setTriggerType(triggerType);
        collectLog.setSectionCode(allSections ? "ALL" : sectionCode);
        collectLog.setFetched(result.getFetched());
        collectLog.setInserted(result.getInserted());
        collectLog.setDuplicated(result.getDuplicated());
        collectLog.setFiltered(result.getFiltered());
        collectLog.setDurationMs(System.currentTimeMillis() - start);
        collectLog.setMessage(summary.length() <= 490 ? summary : summary.substring(0, 490));
        collectLogMapper.insert(collectLog);
        log.info("AI采集板块[{}]完成: {}", sectionCode, collectLog.getMessage());
        return result;
    }

    @Override
    public Page<AiCollectLogVO> logPage(long current, long size) {
        Page<AiCollectLog> page =
                collectLogMapper.selectPageOrderByIdDesc(new Page<>(current, size));
        List<String> codes =
                page.getRecords().stream()
                        .map(AiCollectLog::getSectionCode)
                        .filter(java.util.Objects::nonNull)
                        .distinct()
                        .toList();
        Map<String, SecSection> sectionMap =
                codes.isEmpty()
                        ? Map.of()
                        : collectLogMapper.selectSectionsByCodes(codes).stream()
                                .collect(Collectors.toMap(SecSection::getCode, s -> s));
        Page<AiCollectLogVO> voPage =
                new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(
                page.getRecords().stream()
                        .map(
                                l -> {
                                    AiCollectLogVO vo = new AiCollectLogVO();
                                    org.springframework.beans.BeanUtils.copyProperties(l, vo);
                                    SecSection section =
                                            l.getSectionCode() == null
                                                    ? null
                                                    : sectionMap.get(l.getSectionCode());
                                    vo.setSectionName(section != null ? section.getName() : null);
                                    return vo;
                                })
                        .toList());
        return voPage;
    }

    /** 抓取单个来源：支持 RSS、HTML、图片与 PDF。 图片/扫描件下载到临时文件后执行本地 OCR，识别文字再进入统一 AI 处理管道。 */
    private List<Candidate> fetchSource(AiSource source) throws Exception {
        URL url = new URL(source.getSourceUrl().trim());
        if (!"http".equalsIgnoreCase(url.getProtocol())
                && !"https".equalsIgnoreCase(url.getProtocol())) {
            throw new BizException("采集来源仅支持 HTTP/HTTPS 地址");
        }
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        byte[] body;
        try {
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(Math.max(TIMEOUT_MS, 15000));
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty(
                    "User-Agent", "Mozilla/5.0 (compatible; NHYZ-XSG-SchoolHistoryBot/1.0)");
            conn.setRequestProperty(
                    "Accept",
                    "text/html,application/xhtml+xml,application/xml,image/*,application/pdf,*/*;q=0.8");
            int status = conn.getResponseCode();
            if (status >= 400) {
                throw new BizException("来源返回 HTTP " + status + "，请检查网址、访问权限或网站防盗采集设置");
            }
            body = conn.getInputStream().readNBytes(30 * 1024 * 1024 + 1);
        } finally {
            conn.disconnect();
        }
        if (body.length > 30 * 1024 * 1024) {
            throw new BizException("媒体来源超过 30MB 安全限制");
        }
        String contentType =
                conn.getContentType() == null ? "" : conn.getContentType().toLowerCase();
        String urlPath = source.getSourceUrl().toLowerCase().split("[?#]")[0];
        boolean image =
                contentType.startsWith("image/")
                        || urlPath.matches(".*\\.(jpg|jpeg|png|bmp|gif|tif|tiff|webp)$");
        boolean pdf = contentType.contains("pdf") || urlPath.endsWith(".pdf");
        if (image || pdf) {
            String suffix =
                    pdf
                            ? ".pdf"
                            : urlPath.contains(".")
                                    ? urlPath.substring(urlPath.lastIndexOf('.'))
                                    : ".img";
            java.nio.file.Path temp = java.nio.file.Files.createTempFile("xsg-ai-media-", suffix);
            try {
                java.nio.file.Files.write(temp, body);
                String ocrText = ocrService.extractText(temp.toString()).trim();
                if (ocrText.isEmpty()) {
                    throw new BizException("图片或扫描件未识别出有效文字");
                }
                String fileName = urlPath.substring(urlPath.lastIndexOf('/') + 1);
                String title =
                        source.getSourceName() + " · " + (fileName.isBlank() ? "图片扫描资料" : fileName);
                return List.of(
                        new Candidate(
                                title, source.getSourceUrl(), ocrText, source.getSourceName()));
            } finally {
                java.nio.file.Files.deleteIfExists(temp);
            }
        }
        boolean isRss =
                contentType.contains("xml")
                        || urlPath.endsWith(".xml")
                        || urlPath.endsWith(".rss")
                        || urlPath.endsWith(".atom");
        if (isRss) {
            return parseRss(body, source);
        }
        return parseHtmlList(body, source);
    }

    /**
     * RSS/Atom 解析: JDK 内置 DOM, 禁用 DTD/XInclude/实体展开防 XXE; RSS 取 item 节点, 无 item 时按 Atom 取 entry 节点;
     * 每源最多 {@link #MAX_PER_SOURCE} 条
     */
    private List<Candidate> parseRss(byte[] body, AiSource source) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(body));

        NodeList entries = doc.getElementsByTagName("item");
        boolean atom = entries.getLength() == 0;
        if (atom) {
            entries = doc.getElementsByTagName("entry");
        }
        List<Candidate> items = new ArrayList<>();
        int limit = Math.min(entries.getLength(), MAX_PER_SOURCE);
        for (int i = 0; i < limit; i++) {
            Element el = (Element) entries.item(i);
            String title = firstText(el, "title");
            String link;
            String description;
            if (atom) {
                NodeList linkNodes = el.getElementsByTagName("link");
                link =
                        linkNodes.getLength() > 0
                                ? ((Element) linkNodes.item(0)).getAttribute("href")
                                : null;
                description = firstNonEmpty(firstText(el, "summary"), firstText(el, "content"));
            } else {
                link = firstText(el, "link");
                description =
                        firstNonEmpty(
                                firstText(el, "description"), firstText(el, "content:encoded"));
            }
            if (title != null && !title.isBlank()) {
                items.add(
                        new Candidate(
                                title.trim(),
                                link,
                                description == null ? "" : stripTags(description),
                                source.getSourceName()));
            }
        }
        return items;
    }

    /**
     * HTML 列表页采集: 正则提取 a 标签, innerText 去标签后长度>=8 才保留; href 相对路径以源 URL 为基址解析为绝对地址, javascript:/#
     * 开头丢弃; 每源最多 {@link #MAX_HTML_PER_SOURCE} 条
     */
    private List<Candidate> parseHtmlList(byte[] body, AiSource source) throws Exception {
        String html = decodeBody(body);
        List<Candidate> items = new ArrayList<>();
        java.util.Set<String> mediaUrls = new java.util.LinkedHashSet<>();
        URL base = new URL(source.getSourceUrl());
        Matcher matcher = ANCHOR_PATTERN.matcher(html);
        int articleCount = 0;
        while (matcher.find() && items.size() < MAX_HTML_PER_SOURCE) {
            String href = matcher.group(1).trim();
            String text = stripTags(matcher.group(2)).trim();
            if (href.startsWith("javascript:") || href.startsWith("#")) {
                continue;
            }
            String absolute;
            try {
                absolute = new URL(base, href).toString();
            } catch (Exception e) {
                continue;
            }
            String lowerUrl = absolute.toLowerCase().split("[?#]")[0];
            if (lowerUrl.endsWith(".pdf")) {
                mediaUrls.add(absolute);
            }
            if (text.length() >= 8) {
                String description = "";
                // 前 8 篇详情页继续抓取正文，使摘要、人物/事件/年份提取不再只有标题可用。
                if (articleCount < 8
                        && !lowerUrl.matches(".*\\.(pdf|jpg|jpeg|png|gif|bmp|tif|tiff)$")) {
                    articleCount++;
                    try {
                        description = fetchArticleText(absolute);
                    } catch (Exception e) {
                        log.debug("详情页正文抓取失败[{}]: {}", absolute, e.getMessage());
                    }
                }
                items.add(new Candidate(text, absolute, description, source.getSourceName()));
            }
        }
        Matcher images = IMAGE_PATTERN.matcher(html);
        while (images.find()) {
            try {
                mediaUrls.add(new URL(base, images.group(1).trim()).toString());
            } catch (Exception ignored) {
            }
        }
        int mediaCount = 0;
        for (String mediaUrl : mediaUrls) {
            if (mediaCount++ >= MAX_MEDIA_PER_PAGE) {
                break;
            }
            try {
                AiSource mediaSource = new AiSource();
                mediaSource.setSourceUrl(mediaUrl);
                mediaSource.setSourceName(source.getSourceName() + " · 网页媒体");
                mediaSource.setSectionCode(source.getSectionCode());
                items.addAll(fetchSource(mediaSource));
            } catch (Exception e) {
                log.debug("网页媒体 OCR 跳过[{}]: {}", mediaUrl, e.getMessage());
            }
        }
        return items;
    }

    /** 抓取详情页正文，移除脚本、样式和 HTML 标签，并限制正文大小防止异常页面耗尽内存。 */
    private String fetchArticleText(String articleUrl) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(articleUrl).openConnection();
        try {
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS * 2);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty(
                    "User-Agent", "Mozilla/5.0 (compatible; NHYZ-XSG-SchoolHistoryBot/1.0)");
            if (conn.getResponseCode() >= 400) {
                throw new BizException("详情页返回 HTTP " + conn.getResponseCode());
            }
            byte[] body = conn.getInputStream().readNBytes(5 * 1024 * 1024 + 1);
            String html =
                    decodeBody(body).replaceAll("(?is)<(script|style|noscript)[^>]*>.*?</\\1>", "");
            String text = stripTags(html).replaceAll("\\s+", " ").trim();
            return text.substring(0, Math.min(20000, text.length()));
        } finally {
            conn.disconnect();
        }
    }

    /** 响应体解码: 优先 meta charset 声明; 无声明时按 UTF-8 严格解码, 失败(含中文特征的字节序列非 UTF-8)回退 GBK */
    private String decodeBody(byte[] body) {
        String head = new String(body, 0, Math.min(body.length, 1024), StandardCharsets.ISO_8859_1);
        Matcher matcher = CHARSET_PATTERN.matcher(head);
        if (matcher.find()) {
            try {
                return new String(body, Charset.forName(matcher.group(1)));
            } catch (Exception ignored) {
            }
        }
        try {
            return StandardCharsets.UTF_8
                    .newDecoder()
                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                    .decode(java.nio.ByteBuffer.wrap(body))
                    .toString();
        } catch (Exception e) {
            return new String(body, Charset.forName("GBK"));
        }
    }

    /** 智能分类: 统计每个板块启用词库在标题中的命中数, 得分最高(>0)的板块胜出; 无命中时归来源配置的板块 */
    private String classify(
            String title, Map<String, List<String>> sectionKeywords, String defaultSection) {
        String best = defaultSection;
        int bestScore = 0;
        for (Map.Entry<String, List<String>> entry : sectionKeywords.entrySet()) {
            int score = (int) entry.getValue().stream().filter(title::contains).count();
            if (score > bestScore) {
                bestScore = score;
                best = entry.getKey();
            }
        }
        return best;
    }

    /** 从文本提取首个 19xx/20xx 年份, 无则返回 null(时效筛选用) */
    private Integer extractYear(String text) {
        Matcher m = Pattern.compile("(19\\d{2}|20\\d{2})").matcher(text == null ? "" : text);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }

    /** 规则摘要：按标点分句，优先保留关键词句并截取前两句；未调用大模型，前缀明确标为【规则摘要】 */
    private String makeSummary(
            String title, String description, String sourceName, List<String> keywords) {
        String plain =
                description == null ? "" : stripTags(description).replaceAll("\\s+", " ").trim();
        String body;
        if (plain.isEmpty()) {
            body = String.format("本条为%s采集到的相关内容「%s」, 详情见来源链接。", sourceName, title);
        } else {
            String[] sentences = plain.split("[。！？；]");
            List<String> picked = new ArrayList<>();
            // 含关键词的句子优先
            for (String sentence : sentences) {
                if (!sentence.isBlank() && keywords.stream().anyMatch(sentence::contains)) {
                    picked.add(sentence.trim());
                }
                if (picked.size() >= 2) {
                    break;
                }
            }
            // 关键词句不足时顺序补齐
            for (String sentence : sentences) {
                if (picked.size() >= 2) {
                    break;
                }
                if (!sentence.isBlank() && !picked.contains(sentence.trim())) {
                    picked.add(sentence.trim());
                }
            }
            body = String.join("。", picked) + (picked.isEmpty() ? "" : "。");
            if (body.length() > 120) {
                body = body.substring(0, 120);
            }
        }
        return "【规则摘要】" + body;
    }

    /** 标签提取: 命中关键词 + 从标题提取 2~3 个高频中文词(2~4字词频统计, 过滤停用词), 逗号拼接 */
    private String buildTags(String title, List<String> keywords) {
        List<String> tags = new ArrayList<>(keywords);
        Map<String, Integer> freq = new HashMap<>();
        Matcher matcher = CJK_PATTERN.matcher(title);
        while (matcher.find()) {
            String run = matcher.group();
            // 按 2~4 字窗口生成词频
            for (int len = 2; len <= 4; len++) {
                for (int i = 0; i + len <= run.length(); i++) {
                    String gram = run.substring(i, i + len);
                    if (STOP_WORDS.stream().anyMatch(gram::contains)) {
                        continue;
                    }
                    freq.merge(gram, 1, Integer::sum);
                }
            }
        }
        freq.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .map(Map.Entry::getKey)
                .filter(
                        g ->
                                tags.stream().noneMatch(g::contains)
                                        && tags.stream().noneMatch(k -> g.contains(k)))
                .limit(3)
                .forEach(tags::add);
        return String.join(",", tags.stream().distinct().toList());
    }

    /** 标题归一化: 去空白/标点/转小写, 供精确判重 */
    private String normalize(String title) {
        if (title == null) {
            return "";
        }
        return NORMALIZE_PATTERN.matcher(title).replaceAll("").toLowerCase();
    }

    /** 字符 bigram Jaccard 相似度: |A∩B| / |A∪B|, 大于阈值判为重复 */
    private double bigramJaccard(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        Map<String, Boolean> setA = bigrams(a);
        Map<String, Boolean> setB = bigrams(b);
        long intersection = setA.keySet().stream().filter(setB::containsKey).count();
        long union = setA.size() + setB.size() - intersection;
        return union == 0 ? 0 : (double) intersection / union;
    }

    private Map<String, Boolean> bigrams(String text) {
        Map<String, Boolean> set = new HashMap<>();
        for (int i = 0; i + 2 <= text.length(); i++) {
            set.put(text.substring(i, i + 2), Boolean.TRUE);
        }
        return set;
    }

    /** 标签清洗只移除 HTML 标签，不改动史料正文。 */
    private String stripTags(String html) {
        return html == null ? "" : TAG_PATTERN.matcher(html).replaceAll("");
    }

    private String firstText(Element parent, String tag) {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            return null;
        }
        String text = nodes.item(0).getTextContent();
        return text == null ? null : text.trim();
    }

    private String firstNonEmpty(String a, String b) {
        return (a != null && !a.isBlank()) ? a : b;
    }
}
