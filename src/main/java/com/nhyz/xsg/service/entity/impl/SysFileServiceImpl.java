package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.entity.SysFileService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** 文件上传实现：先以 UUID 临时文件名安全落盘，资料入库时再由标准化服务统一命名和格式。 */
@Slf4j
@Service
@lombok.RequiredArgsConstructor
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile>
        implements SysFileService {

    @Value("${xsg.upload-dir}")
    private String uploadDir;

    private final com.nhyz.xsg.service.business.FileStandardizationService standardizationService;

    @Override
    public SysFile upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }
        String originalName =
                file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
        String suffix = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0) {
            suffix = originalName.substring(dotIndex);
        }
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        File dir = new File(uploadDir, dateDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException("创建上传目录失败");
        }
        File dest = new File(dir, fileName);
        try {
            file.transferTo(dest.getAbsoluteFile());
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BizException("文件保存失败: " + e.getMessage());
        }

        SysFile sysFile = new SysFile();
        sysFile.setOriginalName(originalName);
        sysFile.setFileName(fileName);
        sysFile.setFilePath(dest.getAbsolutePath());
        sysFile.setFileUrl("/files/" + dateDir + "/" + fileName);
        sysFile.setFileSize(file.getSize());
        sysFile.setContentType(file.getContentType());
        sysFile.setBizType(bizType);
        sysFile.setUploaderId(SecurityUtil.getUserId());
        save(sysFile);
        standardizationService.recordHash(sysFile);
        return sysFile;
    }

    @Override
    public SysFile registerExternal(String url, String bizType) {
        java.net.URI uri;
        try {
            uri = java.net.URI.create(url == null ? "" : url.trim());
        } catch (IllegalArgumentException e) {
            throw new BizException("外链地址格式不正确");
        }
        String scheme =
                uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("http", "https").contains(scheme) || uri.getHost() == null) {
            throw new BizException("仅支持有效的 HTTP/HTTPS 外链");
        }
        String path = uri.getPath();
        String fileName =
                path != null && path.contains("/")
                        ? path.substring(path.lastIndexOf('/') + 1)
                        : path;
        if (fileName == null || fileName.isBlank()) {
            fileName = "external-link";
        }
        String lowerName = fileName.toLowerCase(java.util.Locale.ROOT);
        String contentType =
                lowerName.matches(".*\\.(png|jpg|jpeg|gif|webp|bmp|svg)")
                        ? "image/*"
                        : lowerName.matches(".*\\.(mp4|webm|mov|m4v|ogg)")
                                ? "video/*"
                                : lowerName.endsWith(".pdf") ? "application/pdf" : "text/html";

        SysFile sysFile = new SysFile();
        sysFile.setOriginalName(fileName);
        sysFile.setFileName(fileName);
        sysFile.setFileUrl(uri.toString());
        sysFile.setContentType(contentType);
        sysFile.setBizType(bizType);
        sysFile.setUploaderId(SecurityUtil.getUserId());
        sysFile.setCloudStatus("LOCAL");
        save(sysFile);
        return sysFile;
    }

    @Override
    public Page<SysFile> pageQuery(long current, long size) {
        return baseMapper.selectPageOrderByIdDesc(new Page<>(current, size));
    }
}
