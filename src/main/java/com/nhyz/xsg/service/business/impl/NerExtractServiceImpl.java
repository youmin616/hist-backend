package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.service.business.NerExtractService;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 线索提取实现（规则版 NER）
 *
 * <p>人物：称谓前的 2~3 字中文姓名；事件：常见校史活动关键词；时间：19xx/20xx 年份。 用于 AI 采集结果的结构化线索标注，辅助检索与归档。
 */
@Service
public class NerExtractServiceImpl implements NerExtractService {

    /** 称谓前 2~3 字中文姓名（如 雷霁霖院士、王老师） */
    private static final Pattern PERSON_PATTERN =
            Pattern.compile("([\\u4e00-\\u9fa5]{2,3})(?:院士|教授|老师|校长|专家|校友|工程师|经济师|特级教师|督学)");

    /** 排除的伪姓名（学校/地名/机构类常见词，避免误提取） */
    private static final Set<String> PERSON_STOP_WORDS =
            Set.of(
                    "我校", "学校", "宁化", "宁化县", "全县", "全市", "全省", "全国", "教育部", "教育局", "县委", "县政府",
                    "一中", "中学", "小学", "中心", "集团", "市委", "省委", "学生", "教师");

    /** 校史常见事件关键词 */
    private static final List<String> EVENT_WORDS =
            List.of(
                    "校庆", "高考", "中考", "竞赛", "艺术节", "运动会", "挂牌", "授牌", "揭牌", "捐赠", "落成", "开学", "毕业",
                    "培训", "讲座", "展览", "演出", "比赛", "获奖", "颁奖", "共建", "研学", "志愿", "宣讲", "创办", "更名",
                    "合并", "搬迁", "成立", "启用", "验收", "评估", "录取", "晋级", "夺冠", "签约", "植树", "慰问", "消防",
                    "演练", "调研", "参观", "交流", "访问", "返校", "公益", "教研", "课题", "招聘", "军训", "书法", "合唱",
                    "诵读", "读书", "征文", "科技节", "文化节", "体育节", "家长会");

    private static final Pattern YEAR_PATTERN = Pattern.compile("(19\\d{2}|20\\d{2})");

    @Override
    public List<String> extractPersons(String text) {
        Set<String> result = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return List.of();
        }
        Matcher matcher = PERSON_PATTERN.matcher(text);
        while (matcher.find()) {
            String name = matcher.group(1);
            // 称谓前一个字属于常见姓（提高准确率）
            if (!PERSON_STOP_WORDS.contains(name)
                    && !PERSON_STOP_WORDS.contains(name.substring(0, 1))) {
                result.add(name);
            }
        }
        return new ArrayList<>(result);
    }

    @Override
    public List<String> extractEvents(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return EVENT_WORDS.stream().filter(text::contains).toList();
    }

    @Override
    public List<Integer> extractYears(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        Set<Integer> years = new LinkedHashSet<>();
        Matcher matcher = YEAR_PATTERN.matcher(text);
        while (matcher.find()) {
            years.add(Integer.parseInt(matcher.group(1)));
        }
        return new ArrayList<>(years);
    }
}
