package com.nhyz.xsg.service.business;

import java.util.Map;

/**
 * AI 文本辅助生成服务接口: 生成资料简介与摘要
 */
public interface AiTextService {

    /**
     * 根据资料字段生成简介（用于史料著录自动补全）
     *
     * @param fields 字段集：title/year/category/description 等
     * @return 生成的简介文本
     */
    String generateIntro(Map<String, String> fields);

    /**
     * 对长文本生成摘要（含关键词句优先，可切换大模型）
     *
     * @param content 原始文本
     * @return 摘要文本
     */
    String generateSummary(String content);
}
