package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.CloudStorageService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;

/** 数据库备份客户端路径解析测试。 */
class BackupServiceImplTest {

    @TempDir Path tempDir;

    @Test
    void usesConfiguredExecutable() throws Exception {
        BackupServiceImpl service = newService();
        Path executable = Files.createFile(tempDir.resolve("pg_dump"));
        assertTrue(executable.toFile().setExecutable(true));
        ReflectionTestUtils.setField(service, "pgDump", executable.toString());

        String resolved = ReflectionTestUtils.invokeMethod(service, "resolvePgDump");

        assertEquals(executable.toAbsolutePath().toString(), resolved);
    }

    @Test
    void rejectsInvalidConfiguredPath() {
        BackupServiceImpl service = newService();
        String missing = tempDir.resolve("missing/pg_dump").toString();
        ReflectionTestUtils.setField(service, "pgDump", missing);

        BizException exception =
                assertThrows(
                        BizException.class,
                        () -> ReflectionTestUtils.invokeMethod(service, "resolvePgDump"));

        assertTrue(exception.getMessage().contains("xsg.backup.pg-dump 配置无效"));
        assertTrue(exception.getMessage().contains(missing));
    }

    @Test
    void blankConfigurationIncludesDeploymentHint() {
        BackupServiceImpl service = newService();
        ReflectionTestUtils.setField(service, "pgDump", " ");

        BizException exception =
                assertThrows(
                        BizException.class,
                        () -> ReflectionTestUtils.invokeMethod(service, "resolvePgDump"));

        assertTrue(exception.getMessage().contains("PostgreSQL 客户端"));
        assertTrue(exception.getMessage().contains("绝对路径"));
    }

    private BackupServiceImpl newService() {
        return new BackupServiceImpl(mock(CloudStorageService.class), new ObjectMapper());
    }
}
