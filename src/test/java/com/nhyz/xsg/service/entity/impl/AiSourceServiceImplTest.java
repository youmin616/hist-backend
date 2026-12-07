package com.nhyz.xsg.service.entity.impl;

import static org.junit.jupiter.api.Assertions.*;

import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.exception.BizException;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** 采集来源 URL 校验测试。 */
class AiSourceServiceImplTest {

    private final AiSourceServiceImpl service = new AiSourceServiceImpl();

    @Test
    void acceptsHttpAndHttpsUrls() {
        assertDoesNotThrow(() -> validate("https://www.example.com/news?id=1,2"));
        assertDoesNotThrow(() -> validate("http://www.example.com/scan.pdf"));
    }

    @Test
    void rejectsMissingHostAndUnsupportedProtocol() {
        assertThrows(BizException.class, () -> validate("file:///tmp/test.pdf"));
        assertThrows(BizException.class, () -> validate("https:///missing-host"));
    }

    private void validate(String url) {
        AiSource source = new AiSource();
        source.setSectionCode("HISTORY");
        source.setSourceName("测试来源");
        source.setSourceUrl(url);
        ReflectionTestUtils.invokeMethod(service, "validate", source);
    }
}
