package com.nhyz.xsg.service.business.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.BackupRecord;
import com.nhyz.xsg.mapper.BackupRecordMapper;
import com.nhyz.xsg.service.business.BackupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 数据库备份实现: ProcessBuilder 调 mysqldump
 * <p>同步执行, 成功/失败都落一条 backup_record; 失败的残留文件会删除,
 * 记录里的 message 截断到 500 字符防止超长; 库名从 JDBC URL 解析</p>
 */
@Slf4j
@Service
public class BackupServiceImpl extends ServiceImpl<BackupRecordMapper, BackupRecord>
        implements BackupService {

    /** 备份文件存放目录(xsg.backup.dir) */
    @Value("${xsg.backup.dir}")
    private String backupDir;

    /** mysqldump 可执行文件路径(xsg.backup.mysqldump) */
    @Value("${xsg.backup.mysqldump}")
    private String mysqldump;

    /** 数据源 JDBC URL(用于解析库名) */
    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Override
    public BackupRecord doBackup(String type) {
        String fileName = "xsg_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        File dir = new File(backupDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("创建备份目录失败: " + backupDir);
        }
        File target = new File(dir, fileName);

        BackupRecord record = new BackupRecord();
        record.setFileName(fileName);
        record.setFilePath(target.getAbsolutePath());
        record.setBackupType(type);
        try {
            String dbName = parseDbName(datasourceUrl);
            // 组装 mysqldump 命令:
            // --single-transaction 保证 InnoDB 一致性快照备份不锁表;
            // --result-file 直接落盘, 避免重定向编码问题;
            // 密码以 -p 紧跟形式传参(不单独占一个 argv, 否则会被当成交互式提示)
            List<String> command = List.of(
                    mysqldump,
                    "-u" + username,
                    "-p" + password,
                    "--single-transaction",
                    "--result-file=" + target.getAbsolutePath(),
                    dbName);
            Process process = new ProcessBuilder(command).start();
            // 最多等 120 秒, 超时强杀进程, 防止备份线程被大库拖死
            boolean finished = process.waitFor(120, TimeUnit.SECONDS);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!finished) {
                process.destroyForcibly();
                fail(record, target, "备份超时(120秒), 进程已终止");
            } else if (process.exitValue() == 0 && target.exists() && target.length() > 0) {
                // 退出码为 0 且产物非空才算成功(mysqldump 某些错误也可能返回 0)
                record.setStatus(BackupRecord.STATUS_SUCCESS);
                record.setFileSize(target.length());
                record.setMessage("备份成功");
            } else {
                fail(record, target, "mysqldump 退出码=" + process.exitValue() + ", " + summarize(stderr));
            }
        } catch (Exception e) {
            log.error("备份执行异常", e);
            fail(record, target, "执行异常: " + e.getMessage());
        }
        save(record);
        log.info("备份完成: {} {} {}", type, record.getStatus(), record.getFileName());
        return record;
    }

    @Override
    public List<BackupRecord> listAll() {
        return list(new LambdaQueryWrapper<BackupRecord>().orderByDesc(BackupRecord::getId));
    }

    @Override
    public File resolveFile(Long id) {
        BackupRecord record = getById(id);
        if (record == null) {
            throw new BizException("备份记录不存在");
        }
        File file = new File(record.getFilePath());
        if (!file.exists()) {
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
        List<BackupRecord> expired = list(new LambdaQueryWrapper<BackupRecord>()
                .eq(BackupRecord::getBackupType, type)
                .lt(BackupRecord::getCreateTime, threshold));
        for (BackupRecord record : expired) {
            deleteFileQuietly(record.getFilePath());
            removeById(record.getId());
        }
        if (!expired.isEmpty()) {
            log.info("清理{}天前{}备份{}条", retentionDays, type, expired.size());
        }
    }

    /** 记录失败状态并清理不完整的备份文件 */
    private void fail(BackupRecord record, File target, String message) {
        record.setStatus(BackupRecord.STATUS_FAIL);
        record.setMessage(message == null ? null
                : message.substring(0, Math.min(message.length(), 500)));
        deleteFileQuietly(target.getAbsolutePath());
    }

    /** 静默删除文件(失败仅告警, 不阻断主流程) */
    private void deleteFileQuietly(String path) {
        try {
            if (path != null) {
                File file = new File(path);
                if (file.exists() && !file.delete()) {
                    log.warn("删除备份文件失败: {}", path);
                }
            }
        } catch (Exception e) {
            log.warn("删除备份文件异常: {} {}", path, e.getMessage());
        }
    }

    /** 从 JDBC URL 解析库名: 去掉协议前缀后取第一个 / 与 ? 之间的部分 */
    private String parseDbName(String url) {
        // jdbc:mysql://host:port/dbName?params
        String withoutPrefix = url.substring(url.indexOf("://") + 3);
        int slash = withoutPrefix.indexOf('/');
        String afterSlash = slash >= 0 ? withoutPrefix.substring(slash + 1) : withoutPrefix;
        int question = afterSlash.indexOf('?');
        return question >= 0 ? afterSlash.substring(0, question) : afterSlash;
    }

    /** stderr 压缩为单行并截 300 字, 作为失败原因摘要 */
    private String summarize(String stderr) {
        if (stderr == null) {
            return "";
        }
        String oneLine = stderr.replaceAll("\\s+", " ").trim();
        return oneLine.length() <= 300 ? oneLine : oneLine.substring(0, 300);
    }
}
