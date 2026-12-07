package com.nhyz.xsg.service.business.impl;

import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.OcrService;

import lombok.extern.slf4j.Slf4j;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/** 离线 OCR 服务：支持常见图片、电子 PDF 与无文字层的扫描 PDF。 PDF 优先提取真实文字层；没有文字层时逐页渲染为图片，再调用 Tesseract 中文模型。 */
@Slf4j
@Service
public class OcrServiceImpl implements OcrService {

    private static final int MAX_SCAN_PAGES = 20;
    private final ResourceLoader resourceLoader;
    private final String tessDataPath = "./tessdata";
    private volatile Tesseract tesseract;

    public OcrServiceImpl(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /** 初始化内置中文模型，不依赖操作系统另行安装 Tesseract。 */
    private Tesseract engine() {
        if (tesseract == null) {
            synchronized (this) {
                if (tesseract == null) {
                    try {
                        Resource resource =
                                resourceLoader.getResource(
                                        "classpath:tessdata/chi_sim.traineddata");
                        Path targetDir = Path.of(tessDataPath);
                        Files.createDirectories(targetDir);
                        Path target = targetDir.resolve("chi_sim.traineddata");
                        if (!Files.exists(target)) {
                            Files.copy(resource.getInputStream(), target);
                        }
                        Tesseract instance = new Tesseract();
                        instance.setDatapath(tessDataPath);
                        instance.setLanguage("chi_sim");
                        tesseract = instance;
                    } catch (IOException e) {
                        throw new BizException("OCR 初始化失败: " + e.getMessage());
                    }
                }
            }
        }
        return tesseract;
    }

    @Override
    public String extractText(String imagePath) {
        File file = new File(imagePath);
        if (!file.isFile()) {
            throw new BizException("待识别文件不存在");
        }
        try {
            if (isPdf(file)) {
                return extractPdf(file);
            }
            return doOcr(file);
        } catch (TesseractException | IOException e) {
            log.warn("OCR 识别失败: {}", imagePath, e);
            throw new BizException("OCR 识别失败: " + e.getMessage());
        }
    }

    private boolean isPdf(File file) throws IOException {
        if (file.getName().toLowerCase().endsWith(".pdf")) {
            return true;
        }
        try (InputStream input = Files.newInputStream(file.toPath())) {
            byte[] magic = input.readNBytes(5);
            return new String(magic, java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-");
        }
    }

    private String extractPdf(File file) throws IOException, TesseractException {
        try (PDDocument document = Loader.loadPDF(file)) {
            // 电子 PDF 直接读取文字层，避免无意义的图像识别和精度损失。
            String textLayer = new PDFTextStripper().getText(document).trim();
            if (textLayer.length() >= 20) {
                return textLayer;
            }
            PDFRenderer renderer = new PDFRenderer(document);
            StringBuilder result = new StringBuilder();
            int pages = Math.min(document.getNumberOfPages(), MAX_SCAN_PAGES);
            for (int page = 0; page < pages; page++) {
                String text = doOcr(renderer.renderImageWithDPI(page, 220));
                if (!text.isBlank()) {
                    result.append("【第 ")
                            .append(page + 1)
                            .append(" 页】\n")
                            .append(text.trim())
                            .append('\n');
                }
            }
            if (document.getNumberOfPages() > MAX_SCAN_PAGES) {
                result.append("\n（扫描 PDF 单次最多识别前 ").append(MAX_SCAN_PAGES).append(" 页）");
            }
            return result.toString().trim();
        }
    }

    /** Tesseract 实例非线程安全，所有识别调用串行进入同一引擎。 */
    private String doOcr(File image) throws TesseractException {
        Tesseract engine = engine();
        synchronized (engine) {
            return engine.doOCR(image);
        }
    }

    private String doOcr(java.awt.image.BufferedImage image) throws TesseractException {
        Tesseract engine = engine();
        synchronized (engine) {
            return engine.doOCR(image);
        }
    }
}
