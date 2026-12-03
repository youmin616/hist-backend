package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.OcrService;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * OCR 识别实现（Tess4J 内置原生引擎，离线中文识别）
 * <p>启动时把中文训练数据 chi_sim.traineddata 释放到工作目录 tessdata/，
 * 避免依赖系统级 Tesseract 安装。</p>
 */
@Slf4j
@Service
public class OcrServiceImpl implements OcrService {

    private final ResourceLoader resourceLoader;
    private final String tessDataPath = "./tessdata";
    private volatile Tesseract tesseract;

    public OcrServiceImpl(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /** 初始化 OCR 引擎（懒加载，首次使用时释放训练数据） */
    private Tesseract engine() {
        if (tesseract == null) {
            synchronized (this) {
                if (tesseract == null) {
                    try {
                        Resource resource = resourceLoader.getResource("classpath:tessdata/chi_sim.traineddata");
                        Path targetDir = Path.of(tessDataPath);
                        Files.createDirectories(targetDir);
                        Path target = targetDir.resolve("chi_sim.traineddata");
                        if (!Files.exists(target)) {
                            Files.copy(resource.getInputStream(), target);
                        }
                        tesseract = new Tesseract();
                        tesseract.setDatapath(tessDataPath);
                        tesseract.setLanguage("chi_sim");
                    } catch (IOException e) {
                        log.error("OCR 训练数据释放失败", e);
                        throw new BizException("OCR 初始化失败: " + e.getMessage());
                    }
                }
            }
        }
        return tesseract;
    }

    @Override
    public String extractText(String imagePath) {
        File image = new File(imagePath);
        if (!image.exists()) {
            throw new BizException("图片文件不存在");
        }
        try {
            return engine().doOCR(image);
        } catch (TesseractException e) {
            log.error("OCR 识别失败: {}", imagePath, e);
            throw new BizException("OCR 识别失败: " + e.getMessage());
        }
    }
}
