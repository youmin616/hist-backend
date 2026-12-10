package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.service.entity.SysFileService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/** 文件上传与查询 */
@RestController
@RequiredArgsConstructor
public class FileController {

    private final SysFileService fileService;

    /**
     * 后台文件上传（POST /file/upload，需登录）<br>
     * 参数 file：上传文件；bizType：业务类型（归档目录用，可选）；返回 fileId 与访问 url。
     */
    @PostMapping("/file/upload")
    @OpLog(value = "上传文件", module = "文件管理")
    public R<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String bizType) {
        SysFile sysFile = fileService.upload(file, bizType);
        Map<String, Object> result = new HashMap<>();
        result.put("fileId", sysFile.getId());
        result.put("url", sysFile.getFileUrl());
        return R.ok(result);
    }

    /** 登记案例 VR/原文等外链附件，仅保存地址，不抓取或代理第三方内容。 */
    @PostMapping("/file/external")
    @OpLog(value = "登记外链附件", module = "文件管理")
    public R<Map<String, Object>> registerExternal(@RequestBody Map<String, String> body) {
        SysFile sysFile = fileService.registerExternal(body.get("url"), body.get("bizType"));
        Map<String, Object> result = new HashMap<>();
        result.put("fileId", sysFile.getId());
        result.put("url", sysFile.getFileUrl());
        return R.ok(result);
    }

    /**
     * 分页查询文件记录（GET /system/file/page，需登录）<br>
     * 查看已上传文件的归档记录。
     */
    @GetMapping("/system/file/page")
    public R<PageResult<SysFile>> page(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<SysFile> page = fileService.pageQuery(current, size);
        return R.ok(PageResult.of(page));
    }
}
