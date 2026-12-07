package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmResultPackage;
import com.nhyz.xsg.entity.vo.ResultPackageVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.PmResultPackageService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** 成果归档包接口（需登录） */
@RestController
@RequestMapping("/pm")
@RequiredArgsConstructor
public class PmResultPackageController {

    private final PmResultPackageService packageService;
    private final com.nhyz.xsg.service.business.PmAccessService accessService;

    /**
     * 生成成果 ZIP 并归档（POST /pm/project/{id}/package，需登录）<br>
     * body: {title?, remark?}；归档后记录锁定不可修改
     */
    @OpLog(value = "生成成果归档包", module = "项目管理")
    @PostMapping("/project/{id}/package")
    public R<ResultPackageVO> createPackage(
            @PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String title = body == null ? null : body.get("title");
        String remark = body == null ? null : body.get("remark");
        return R.ok(packageService.createPackage(id, title, remark));
    }

    /** 项目归档包列表（GET /pm/package/list?projectId，需登录） */
    @GetMapping("/package/list")
    public R<List<ResultPackageVO>> list(Long projectId) {
        return R.ok(packageService.listByProject(projectId));
    }

    /** 下载归档包（GET /pm/package/download/{id}，需登录） */
    @GetMapping("/package/download/{id}")
    public ResponseEntity<FileSystemResource> download(@PathVariable Long id) throws Exception {
        PmResultPackage record = packageService.getById(id);
        if (record == null) {
            throw new BizException("归档包不存在");
        }
        accessService.requireMember(record.getProjectId());
        Path path = Path.of(record.getFilePath());
        if (!Files.exists(path)) {
            throw new BizException("归档包文件已丢失");
        }
        String filename = record.getTitle() + ".zip";
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''"
                                + java.net.URLEncoder.encode(
                                        filename, java.nio.charset.StandardCharsets.UTF_8))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(path));
    }
}
