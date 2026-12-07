package com.nhyz.xsg.service.entity.impl;

import static org.junit.jupiter.api.Assertions.*;

import com.nhyz.xsg.entity.po.SysOperationLog;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

/** 操作日志哈希输入完整性测试。 */
class SysOperationLogServiceImplTest {

    @Test
    void hashIsDeterministicAndSensitiveToBusinessFields() {
        SysOperationLogServiceImpl service = new SysOperationLogServiceImpl();
        SysOperationLog log = new SysOperationLog();
        log.setUsername("admin");
        log.setModule("AI探查");
        log.setDescription("手动探查");
        log.setRequestUrl("POST /api/ai/collect/trigger");
        log.setParams("[{\"sectionCode\":\"HISTORY\"}]");
        log.setStatus(1);
        log.setCreateTime(LocalDateTime.of(2026, 12, 2, 10, 0));
        String first = ReflectionTestUtils.invokeMethod(service, "calculateHash", log);
        String second = ReflectionTestUtils.invokeMethod(service, "calculateHash", log);
        assertEquals(first, second);
        log.setDescription("篡改后的操作");
        assertNotEquals(first, ReflectionTestUtils.invokeMethod(service, "calculateHash", log));
    }
}
