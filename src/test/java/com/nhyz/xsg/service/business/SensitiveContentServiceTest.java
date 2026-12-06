package com.nhyz.xsg.service.business;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 敏感内容扫描的纯单元测试，不依赖数据库或 Spring 容器。 */
class SensitiveContentServiceTest {

    private final SensitiveContentService service = new SensitiveContentService();

    @Test
    void detectsAndDeduplicatesSensitiveWords() {
        SensitiveContentService.ScanResult result = service.scan("标题", "包含赌博和赌博的内容");
        assertTrue(result.hit());
        assertEquals(1, result.hitWords().size());
        assertEquals("赌博", result.hitWords().get(0));
    }

    @Test
    void ignoresNullAndNormalText() {
        SensitiveContentService.ScanResult result = service.scan(null, "宁化一中校史资料");
        assertFalse(result.hit());
        assertTrue(result.hitWords().isEmpty());
    }
}
