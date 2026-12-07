package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.service.business.AiTextService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * AI 文本辅助生成实现
 *
 * <p>默认使用规则式生成（关键词提取 + 模板组装，离线可用）； 配置 xsg.llm.*（OpenAI 兼容接口）后优先调用大模型生成更自然的简介与摘要。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiTextServiceImpl implements AiTextService {

    private final RestTemplate restTemplate = new RestTemplate();

    /** 大模型接口地址（OpenAI 兼容 /chat/completions，留空则用规则式生成） */
    @Value("${xsg.llm.endpoint:}")
    private String llmEndpoint;

    @Value("${xsg.llm.api-key:}")
    private String llmApiKey;

    @Value("${xsg.llm.model:}")
    private String llmModel;

    @Override
    public String generateIntro(Map<String, String> fields) {
        String title = fields.getOrDefault("title", "");
        String year = fields.getOrDefault("year", "");
        String category = fields.getOrDefault("category", "史料");
        String description = fields.getOrDefault("description", "");
        if (StringUtils.hasText(llmEndpoint)
                && StringUtils.hasText(llmApiKey)
                && StringUtils.hasText(llmModel)) {
            try {
                return callLlm(
                        "请为以下校史资料写一段80字左右的中文简介，要求客观准确、语言通顺：\n"
                                + "标题："
                                + title
                                + "\n分类："
                                + category
                                + "\n年代："
                                + year
                                + "\n已有描述："
                                + description);
            } catch (Exception e) {
                log.warn("大模型调用失败，回退规则式生成: {}", e.getMessage());
            }
        }
        // 规则式生成：按字段组装自然段
        StringBuilder intro = new StringBuilder();
        if (StringUtils.hasText(year)) {
            intro.append(year).append("，");
        }
        if (StringUtils.hasText(title)) {
            intro.append("本校").append(category).append("资料《").append(title).append("》");
        } else {
            intro.append("本校").append(category).append("资料");
        }
        if (StringUtils.hasText(description)) {
            String plain = description.replaceAll("\\s+", " ").trim();
            intro.append("，").append(plain.length() > 80 ? plain.substring(0, 80) + "…" : plain);
        } else {
            intro.append("，系学校校史馆馆藏资料，具有校史研究与纪念价值。");
        }
        return intro.toString();
    }

    @Override
    public String generateSummary(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        if (StringUtils.hasText(llmEndpoint)
                && StringUtils.hasText(llmApiKey)
                && StringUtils.hasText(llmModel)) {
            try {
                return callLlm("请将以下内容压缩为100字以内的中文摘要，保留关键事实：\n" + content);
            } catch (Exception e) {
                log.warn("大模型调用失败，回退规则式生成: {}", e.getMessage());
            }
        }
        // 规则式摘要：按标点分句，取前两句，截断 120 字
        String plain = content.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
        String[] sentences = plain.split("[。！？；]");
        StringBuilder summary = new StringBuilder();
        for (String sentence : sentences) {
            if (sentence.isBlank()) {
                continue;
            }
            if (summary.length() > 0) {
                summary.append("。");
            }
            summary.append(sentence.trim());
            if (summary.length() >= 120) {
                break;
            }
        }
        return summary.length() > 120 ? summary.substring(0, 120) + "…" : summary.toString();
    }

    /** 调用 OpenAI 兼容大模型接口生成文本 */
    private String callLlm(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llmApiKey);
        Map<String, Object> body =
                Map.of(
                        "model",
                        llmModel,
                        "messages",
                        List.of(Map.of("role", "user", "content", prompt)));
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        Map<String, Object> response = restTemplate.postForObject(llmEndpoint, entity, Map.class);
        if (response == null) {
            throw new IllegalStateException("大模型返回为空");
        }
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("大模型无有效返回");
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return ((String) message.get("content")).trim();
    }
}
