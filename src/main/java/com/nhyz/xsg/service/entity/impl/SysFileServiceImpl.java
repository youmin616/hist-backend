package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.entity.SysFileService;
import com.nhyz.xsg.security.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传实现: 磁盘按 "上传根目录/yyyyMM/" 分月目录存储, 文件名 UUID 去冲突,
 * 入库记录保存原始文件名与可访问 URL(/files/yyyyMM/xxx)。
 */
@Slf4j
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {

    @Value("${xsg.upload-dir}")
    private String uploadDir;

    @Override
    public SysFile upload(MultipartFile file, String bizType) {
        if (file == null || file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }
        String originalName = file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
        String suffix = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex >= 0) {
            suffix = originalName.substring(dotIndex);
        }
        // 按 yyyyMM 分目录存储, 避免单目录文件过多, 也便于按月归档清理
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        // UUID 重命名防止同名文件互相覆盖, 保留原后缀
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
        // 史料标准化: 图片超 1920px 宽自动等比压缩(统一尺寸, 控制展厅加载体积)
        if (suffix.matches("(?i)\\.(jpg|jpeg|png|webp)")) {
            compressImage(dest, suffix);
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
        return sysFile;
    }

    @Override
    public Page<SysFile> pageQuery(long current, long size) {
        return page(new Page<>(current, size),
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysFile>()
                        .orderByDesc(SysFile::getId));
    }

    /** 图片等比压缩: 宽超 1920px 时按比例缩小并覆盖原文件(失败不阻断上传) */
    private void compressImage(File dest, String suffix) {
        try {
            java.awt.image.BufferedImage src = javax.imageio.ImageIO.read(dest);
            if (src == null || src.getWidth() <= 1920) {
                return;
            }
            int width = 1920;
            int height = (int) (src.getHeight() * 1920.0 / src.getWidth());
            java.awt.image.BufferedImage scaled = new java.awt.image.BufferedImage(
                    width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, width, height, null);
            g.dispose();
            // 统一写回 JPG 编码统一格式(PNG 透明图可能失真, 校史照片场景可接受)
            javax.imageio.ImageIO.write(scaled, "jpg", dest);
            log.info("图片已压缩至 1920px: {}", dest.getName());
        } catch (Exception e) {
            log.warn("图片压缩失败(保留原图): {}", e.getMessage());
        }
    }
}
