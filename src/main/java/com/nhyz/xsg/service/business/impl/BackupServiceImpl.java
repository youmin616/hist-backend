package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.entity.po.BackupRecord;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.BackupRecordMapper;
import com.nhyz.xsg.service.business.BackupService;
import com.nhyz.xsg.service.business.CloudStorageService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 本地 ZIP 备份实现：优先 pg_dump，不可用时自动切换 JDBC COPY；SQL、uploads、manifest 与 SHA256 清单一并打包。
 * 日/月/手动共用此流程；云镜像失败不会改变已经成功的本地备份状态。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BackupServiceImpl extends ServiceImpl<BackupRecordMapper, BackupRecord>
        implements BackupService {

    private final CloudStorageService cloudStorageService;
    private final ObjectMapper objectMapper;
    private final JdbcBackupExporter jdbcBackupExporter;

    @Value("${xsg.backup.dir}")
    private String backupDir;

    @Value("${xsg.backup.pg-dump}")
    private String pgDump;

    @Value("${xsg.upload-dir}")
    private String uploadDir;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Override
    public BackupRecord doBackup(String type) {
        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "xsg_" + timestamp + "_" + type + ".zip";
        Path dir = Path.of(backupDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new BizException("创建备份目录失败: " + backupDir);
        }
        Path target = dir.resolve(fileName);
        Path sqlFile = null;
        Path processLog = null;

        BackupRecord record = new BackupRecord();
        record.setFileName(fileName);
        record.setFilePath(target.toAbsolutePath().toString());
        record.setBackupType(type);
        record.setCloudStatus(BackupRecord.CLOUD_LOCAL);
        try {
            String dbName = parseDbName(datasourceUrl);
            sqlFile = Files.createTempFile(dir, ".pgdump-", ".sql");
            processLog = Files.createTempFile(dir, ".pgdump-", ".log");
            String backupEngine = exportDatabase(sqlFile, processLog, dbName);
            BackupStats stats = writeBackupZip(target, sqlFile, dbName, type, now, backupEngine);

            record.setStatus(BackupRecord.STATUS_SUCCESS);
            record.setFileSize(Files.size(target));
            String cloudKey =
                    "backups/"
                            + now.format(DateTimeFormatter.ofPattern("yyyy/MM"))
                            + "/"
                            + fileName;
            CloudStorageService.CloudUploadResult cloudResult =
                    cloudStorageService.put(target, cloudKey);
            record.setCloudStatus(cloudResult.status());
            record.setCloudKey(cloudResult.key());
            record.setMessage(
                    limit(
                            "本地备份成功（"
                                    + backupEngine
                                    + "；SQL + uploads 文件 "
                                    + stats.fileCount
                                    + " 个）；"
                                    + cloudResult.message()));
            if (BackupRecord.CLOUD_FAIL.equals(cloudResult.status())) {
                log.warn("本地备份成功但云镜像失败: file={}, reason={}", fileName, cloudResult.message());
            }
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            log.error("备份执行异常", e);
            fail(record, target, "备份失败: " + e.getMessage());
        } finally {
            deletePathQuietly(sqlFile);
            deletePathQuietly(processLog);
        }
        save(record);
        log.info(
                "备份完成: {} local={} cloud={} file={}",
                type,
                record.getStatus(),
                record.getCloudStatus(),
                record.getFileName());
        return record;
    }

    /** 仅在操作系统缺少客户端时切换 JDBC；认证失败、版本不兼容、超时等真实 pg_dump 错误仍原样失败。 */
    private String exportDatabase(Path sqlFile, Path processLog, String dbName) throws Exception {
        try {
            runPgDump(sqlFile, processLog, dbName);
            return "PG_DUMP";
        } catch (PgDumpUnavailableException e) {
            log.warn("pg_dump 不可用，自动切换 JDBC 备份: {}", e.getMessage());
            Files.writeString(processLog, e.getMessage(), StandardCharsets.UTF_8);
            jdbcBackupExporter.export(sqlFile);
            if (!Files.isRegularFile(sqlFile) || Files.size(sqlFile) == 0) {
                throw new BizException("JDBC 备份未生成有效 SQL 文件");
            }
            return "JDBC_FALLBACK";
        }
    }

    /** pg_dump 导出纯 SQL，错误输出重定向到临时日志以避免进程管道阻塞。 优先使用显式配置，其次探测常见安装目录，最后交给操作系统 PATH 查找。 */
    private void runPgDump(Path sqlFile, Path processLog, String dbName) throws Exception {
        HostPort hostPort = parseHostPort(datasourceUrl);
        String executable = resolvePgDump();
        List<String> command =
                List.of(
                        executable,
                        "-h",
                        hostPort.host(),
                        "-p",
                        hostPort.port(),
                        "-U",
                        username,
                        "-d",
                        dbName,
                        "-f",
                        sqlFile.toAbsolutePath().toString(),
                        "--no-owner",
                        "--no-acl");
        ProcessBuilder builder =
                new ProcessBuilder(command)
                        .redirectErrorStream(true)
                        .redirectOutput(ProcessBuilder.Redirect.to(processLog.toFile()));
        // 通过环境变量传密码，避免出现在进程参数中
        builder.environment().put("PGPASSWORD", password == null ? "" : password);
        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new PgDumpUnavailableException(
                    pgDumpNotFoundMessage(executable) + "；系统错误: " + e.getMessage());
        }
        boolean finished = process.waitFor(120, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            process.waitFor(5, TimeUnit.SECONDS);
            throw new BizException("pg_dump 备份超时(120秒)，进程已终止");
        }
        if (Thread.currentThread().isInterrupted()) {
            throw new BizException("备份线程被中断");
        }
        String processMessage = new String(Files.readAllBytes(processLog), StandardCharsets.UTF_8);
        if (process.exitValue() != 0) {
            throw new BizException(
                    "pg_dump 退出码=" + process.exitValue() + ", " + summarize(processMessage));
        }
        if (!Files.isRegularFile(sqlFile) || Files.size(sqlFile) == 0) {
            throw new BizException("pg_dump 未生成有效 SQL 文件, " + summarize(processMessage));
        }
    }

    /** 解析备份客户端位置；显式路径无效时标记为客户端不可用，由上层决定是否使用 JDBC。 */
    private String resolvePgDump() {
        String configured = pgDump == null ? "" : pgDump.trim();
        if (configured.isEmpty()) {
            throw new PgDumpUnavailableException(pgDumpNotFoundMessage("未配置"));
        }
        boolean explicitPath =
                Path.of(configured).isAbsolute()
                        || configured.contains("/")
                        || configured.contains("\\");
        if (explicitPath) {
            Path path = Path.of(configured);
            if (Files.isRegularFile(path) && Files.isExecutable(path)) {
                return path.toAbsolutePath().toString();
            }
            throw new PgDumpUnavailableException(
                    "xsg.backup.pg-dump 配置无效，文件不存在或不可执行: " + configured);
        }
        List<String> candidates =
                List.of(
                        "/usr/bin/pg_dump",
                        "/usr/pgsql-16/bin/pg_dump",
                        "/usr/lib/postgresql/16/bin/pg_dump",
                        "/usr/local/bin/pg_dump",
                        "C:\\Program Files\\PostgreSQL\\16\\bin\\pg_dump.exe");
        for (String candidate : candidates) {
            Path path = Path.of(candidate);
            if (Files.isRegularFile(path) && Files.isExecutable(path)) {
                return path.toString();
            }
        }
        // 保留 PATH 查找能力；操作系统找不到时由上层自动使用 JDBC。
        return configured;
    }

    private String pgDumpNotFoundMessage(String executable) {
        return "服务器无法执行 pg_dump（"
                + executable
                + "），将自动使用 JDBC 备份。也可安装与数据库服务端相同大版本的 PostgreSQL 客户端，"
                + "并将 xsg.backup.pg-dump 配置为 pg_dump 可执行文件的绝对路径";
    }

    /** 仅表示本机没有可用客户端，不能与 pg_dump 已启动后的执行错误混为一谈。 */
    private static class PgDumpUnavailableException extends BizException {
        private PgDumpUnavailableException(String message) {
            super(message);
        }
    }

    private BackupStats writeBackupZip(
            Path target,
            Path sqlFile,
            String dbName,
            String type,
            LocalDateTime createdAt,
            String backupEngine)
            throws IOException {
        BackupStats stats = new BackupStats();
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(target))) {
            BackupArchive archive = new BackupArchive(zos);
            ArchivedFile sql = archive.file(sqlFile, "database/" + dbName + ".sql");

            Path uploadRoot = Path.of(uploadDir);
            if (Files.isDirectory(uploadRoot)) {
                List<Path> files;
                try (Stream<Path> paths = Files.walk(uploadRoot)) {
                    files =
                            paths.filter(
                                            path ->
                                                    Files.isRegularFile(
                                                            path, LinkOption.NOFOLLOW_LINKS))
                                    .sorted()
                                    .toList();
                }
                for (Path file : files) {
                    String relative =
                            uploadRoot.relativize(file).toString().replace(File.separatorChar, '/');
                    // 任一 uploads 文件读取失败则让本次本地备份失败，避免留下无校验值的部分条目。
                    ArchivedFile archived = archive.file(file, "uploads/" + relative);
                    stats.fileCount++;
                    stats.fileBytes += archived.size;
                }
            } else {
                stats.warnings.add("uploads 目录不存在或不是目录，本次仅备份数据库 SQL");
            }

            Map<String, Object> manifest = new LinkedHashMap<>();
            manifest.put("backupType", type);
            manifest.put("createdAt", createdAt.toString());
            manifest.put("databaseName", dbName);
            manifest.put("databaseEngine", backupEngine);
            manifest.put("databaseSqlEntry", sql.entryName);
            manifest.put("databaseSqlBytes", sql.size);
            manifest.put("uploadsEntry", "uploads/");
            manifest.put("uploadFileCount", stats.fileCount);
            manifest.put("uploadFileBytes", stats.fileBytes);
            manifest.put("warnings", stats.warnings);
            manifest.put("checksumAlgorithm", "SHA-256");
            manifest.put("checksumsEntry", "checksums.sha256");
            byte[] manifestBytes =
                    objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(manifest);
            archive.bytes("manifest.json", manifestBytes);
            archive.bytes(
                    "checksums.sha256",
                    (String.join("\n", archive.checksums) + "\n").getBytes(StandardCharsets.UTF_8),
                    false);
        }
        return stats;
    }

    @Override
    public List<BackupRecord> listAll() {
        return baseMapper.selectAllOrderByIdDesc();
    }

    @Override
    public File resolveFile(Long id) {
        BackupRecord record = getById(id);
        if (record == null) {
            throw new BizException("备份记录不存在");
        }
        File file = new File(record.getFilePath());
        if (!file.isFile()) {
            throw new BizException("备份文件已不存在: " + record.getFileName());
        }
        return file;
    }

    @Override
    public void deleteBackup(Long id) {
        BackupRecord record = getById(id);
        if (record == null) {
            throw new BizException("备份记录不存在");
        }
        deleteFileQuietly(record.getFilePath());
        removeById(id);
    }

    @Override
    public void cleanup(String type, int retentionDays) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(retentionDays);
        List<BackupRecord> expired = baseMapper.selectExpired(type, threshold);
        for (BackupRecord record : expired) {
            deleteFileQuietly(record.getFilePath());
            removeById(record.getId());
        }
        if (!expired.isEmpty()) {
            log.info("清理{}天前{}备份{}条", retentionDays, type, expired.size());
        }
    }

    /** 记录本地失败并清理不完整 ZIP；未发起云上传时保持 LOCAL。 */
    private void fail(BackupRecord record, Path target, String message) {
        record.setStatus(BackupRecord.STATUS_FAIL);
        record.setCloudStatus(BackupRecord.CLOUD_LOCAL);
        record.setCloudKey(null);
        record.setMessage(limit(message));
        deletePathQuietly(target);
    }

    private void deleteFileQuietly(String path) {
        deletePathQuietly(path == null ? null : Path.of(path));
    }

    private void deletePathQuietly(Path path) {
        try {
            if (path != null) {
                Files.deleteIfExists(path);
            }
        } catch (Exception e) {
            log.warn("删除备份临时/残留文件失败: {} {}", path, e.getMessage());
        }
    }

    /** 从 JDBC URL 解析库名: 去掉协议前缀后取第一个 / 与 ? 之间的部分。 */
    private String parseDbName(String url) {
        String withoutPrefix = url.substring(url.indexOf("://") + 3);
        int slash = withoutPrefix.indexOf('/');
        String afterSlash = slash >= 0 ? withoutPrefix.substring(slash + 1) : withoutPrefix;
        int question = afterSlash.indexOf('?');
        String dbName = question >= 0 ? afterSlash.substring(0, question) : afterSlash;
        if (dbName.isBlank()) {
            throw new BizException("无法从数据源 URL 解析数据库名");
        }
        return dbName;
    }

    /** 从 JDBC URL 解析 host/port，缺省为 localhost:5432。 */
    private HostPort parseHostPort(String url) {
        String withoutPrefix = url.substring(url.indexOf("://") + 3);
        int slash = withoutPrefix.indexOf('/');
        String hostPort = slash >= 0 ? withoutPrefix.substring(0, slash) : withoutPrefix;
        if (hostPort.isBlank()) {
            return new HostPort("localhost", "5432");
        }
        // 忽略 user@host 形式中的 user
        int at = hostPort.lastIndexOf('@');
        if (at >= 0) {
            hostPort = hostPort.substring(at + 1);
        }
        if (hostPort.startsWith("[")) {
            int end = hostPort.indexOf(']');
            String host = hostPort.substring(1, end);
            String port = "5432";
            if (end + 1 < hostPort.length() && hostPort.charAt(end + 1) == ':') {
                port = hostPort.substring(end + 2);
            }
            return new HostPort(host, port);
        }
        int colon = hostPort.lastIndexOf(':');
        if (colon >= 0) {
            return new HostPort(hostPort.substring(0, colon), hostPort.substring(colon + 1));
        }
        return new HostPort(hostPort, "5432");
    }

    private record HostPort(String host, String port) {}

    private String summarize(String value) {
        if (value == null) {
            return "";
        }
        String oneLine = value.replaceAll("\\s+", " ").trim();
        return oneLine.length() <= 300 ? oneLine : oneLine.substring(0, 300);
    }

    private String limit(String message) {
        if (message == null) {
            return null;
        }
        return message.length() <= 500 ? message : message.substring(0, 500);
    }

    /** 单个备份 ZIP 的条目、SHA256 与重名管理。 */
    private static class BackupArchive {
        private final ZipOutputStream zos;
        private final Set<String> names = new HashSet<>();
        private final List<String> checksums = new ArrayList<>();

        private BackupArchive(ZipOutputStream zos) {
            this.zos = zos;
        }

        private ArchivedFile file(Path source, String entryName) throws IOException {
            String actualName = uniqueName(entryName);
            MessageDigest digest = sha256();
            long size = 0;
            zos.putNextEntry(new ZipEntry(actualName));
            try (InputStream in = Files.newInputStream(source)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) >= 0) {
                    if (read == 0) {
                        continue;
                    }
                    zos.write(buffer, 0, read);
                    digest.update(buffer, 0, read);
                    size += read;
                }
            } finally {
                zos.closeEntry();
            }
            checksums.add(HexFormat.of().formatHex(digest.digest()) + "  " + actualName);
            return new ArchivedFile(actualName, size);
        }

        private void bytes(String entryName, byte[] bytes) throws IOException {
            bytes(entryName, bytes, true);
        }

        private void bytes(String entryName, byte[] bytes, boolean checksum) throws IOException {
            String actualName = uniqueName(entryName);
            zos.putNextEntry(new ZipEntry(actualName));
            zos.write(bytes);
            zos.closeEntry();
            if (checksum) {
                checksums.add(HexFormat.of().formatHex(sha256().digest(bytes)) + "  " + actualName);
            }
        }

        private MessageDigest sha256() {
            try {
                return MessageDigest.getInstance("SHA-256");
            } catch (Exception e) {
                throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
            }
        }

        private String uniqueName(String entryName) {
            String safe = safeEntryName(entryName);
            if (names.add(safe)) {
                return safe;
            }
            int slash = safe.lastIndexOf('/');
            int dot = safe.lastIndexOf('.');
            int split = dot > slash ? dot : safe.length();
            String base = safe.substring(0, split);
            String extension = safe.substring(split);
            int sequence = 2;
            String candidate;
            do {
                candidate = base + "_" + sequence++ + extension;
            } while (!names.add(candidate));
            return candidate;
        }

        private String safeEntryName(String entryName) {
            String normalized = entryName == null ? "" : entryName.replace('\\', '/');
            List<String> safeSegments = new ArrayList<>();
            for (String segment : normalized.split("/")) {
                String safe = segment.replaceAll("[\\p{Cntrl}:?*\"<>|]", "_").trim();
                if (safe.isBlank() || ".".equals(safe)) {
                    continue;
                }
                safeSegments.add("..".equals(safe) ? "__" : safe);
            }
            return safeSegments.isEmpty() ? "unnamed" : String.join("/", safeSegments);
        }
    }

    private record ArchivedFile(String entryName, long size) {}

    private static class BackupStats {
        private int fileCount;
        private long fileBytes;
        private final List<String> warnings = new ArrayList<>();
    }
}
