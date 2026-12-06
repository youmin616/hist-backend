package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.BackupRecord;
import com.nhyz.xsg.service.business.BackupService;
import com.nhyz.xsg.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 数据备份运维(仅 ADMIN)
 */
@RestController
@RequestMapping("/backup")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService backupService;

    /**
     * 手动触发 ZIP 备份（POST /backup/run，需登录且仅 ADMIN）<br>
     * 打包数据库 SQL 与 uploads 文件，并返回本地及云镜像状态。
     */
    @PostMapping("/run")
    @OpLog(value = "手动备份数据库", module = "数据备份")
    public R<BackupRecord> run() {
        requireAdmin();
        return R.ok(backupService.doBackup(BackupRecord.TYPE_MANUAL));
    }

    /**
     * 查询备份记录列表（GET /backup/list，需登录且仅 ADMIN）
     */
    @GetMapping("/list")
    public R<List<BackupRecord>> list() {
        requireAdmin();
        return R.ok(backupService.listAll());
    }

    /**
     * 下载备份文件（GET /backup/download/{id}，需登录且仅 ADMIN）<br>
     * 以附件流形式返回，文件名做 URL 编码以兼容中文名。
     */
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        requireAdmin();
        BackupRecord record = backupService.getById(id);
        File file = backupService.resolveFile(id);
        String encoded = URLEncoder.encode(record.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encoded)
                .body(new FileSystemResource(file));
    }

    /**
     * 删除备份（DELETE /backup/{id}，需登录且仅 ADMIN）<br>
     * 同时删除备份记录与磁盘上的备份文件。
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除备份", module = "数据备份")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        backupService.deleteBackup(id);
        return R.ok();
    }

    /** 校验当前用户为 ADMIN，否则抛 403 */
    private void requireAdmin() {
        if (!SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅管理员可执行备份运维操作");
        }
    }
}
