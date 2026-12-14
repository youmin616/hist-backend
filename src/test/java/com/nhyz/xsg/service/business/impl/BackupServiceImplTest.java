package com.nhyz.xsg.service.business.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.CloudStorageService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.zip.ZipFile;

/** 数据库备份客户端路径解析、JDBC 兜底与清单测试。 */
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
        assertTrue(exception.getMessage().contains("JDBC"));
    }

    @Test
    void fallsBackToJdbcWhenClientIsUnavailable() throws Exception {
        JdbcBackupExporter exporter = mock(JdbcBackupExporter.class);
        BackupServiceImpl service = newService(exporter);
        ReflectionTestUtils.setField(service, "pgDump", " ");
        ReflectionTestUtils.setField(service, "datasourceUrl", "jdbc:postgresql://localhost/xsg");
        Path sql = tempDir.resolve("fallback.sql");
        Path log = Files.createFile(tempDir.resolve("fallback.log"));
        doAnswer(
                        invocation -> {
                            Files.writeString(sql, "-- JDBC backup\n");
                            return null;
                        })
                .when(exporter)
                .export(sql);

        String engine =
                ReflectionTestUtils.invokeMethod(service, "exportDatabase", sql, log, "xsg");

        assertEquals("JDBC_FALLBACK", engine);
        assertEquals("-- JDBC backup\n", Files.readString(sql));
        verify(exporter).export(sql);
    }

    @Test
    void manifestRecordsJdbcFallback() throws Exception {
        BackupServiceImpl service = newService();
        ReflectionTestUtils.setField(service, "uploadDir", tempDir.resolve("uploads").toString());
        Path sql = Files.writeString(tempDir.resolve("backup.sql"), "SELECT 1;\n");
        Path target = tempDir.resolve("backup.zip");

        ReflectionTestUtils.invokeMethod(
                service,
                "writeBackupZip",
                target,
                sql,
                "xsg",
                "MANUAL",
                LocalDateTime.of(2026, 12, 14, 12, 0),
                "JDBC_FALLBACK");

        try (ZipFile zip = new ZipFile(target.toFile())) {
            JsonNode manifest =
                    new ObjectMapper().readTree(zip.getInputStream(zip.getEntry("manifest.json")));
            assertEquals("JDBC_FALLBACK", manifest.get("databaseEngine").asText());
            assertEquals("database/xsg.sql", manifest.get("databaseSqlEntry").asText());
        }
    }

    private BackupServiceImpl newService() {
        return newService(mock(JdbcBackupExporter.class));
    }

    private BackupServiceImpl newService(JdbcBackupExporter exporter) {
        return new BackupServiceImpl(mock(CloudStorageService.class), new ObjectMapper(), exporter);
    }
}
