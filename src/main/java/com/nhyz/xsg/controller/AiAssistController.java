package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.mapper.SysFileMapper;
import com.nhyz.xsg.service.business.AiTextService;
import com.nhyz.xsg.service.business.OcrService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * OCR 识别与 AI 辅助生成接口（需登录）
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiAssistController {

    private final OcrService ocrService;
    private final AiTextService aiTextService;
    private final SysFileMapper sysFileMapper;

    /**
     * OCR 识别（POST /ai/ocr/extract，需登录）<br>
     * 参数 {fileId}：sys_file 中的图片文件 ID，返回识别出的文本。
     */
    @OpLog(value = "OCR 图片文字识别", module = "AI探查")
    @PostMapping("/ocr/extract")
    public R<String> ocrExtract(@RequestBody Map<String, Long> body) {
        Long fileId = body.get("fileId");
        SysFile file = sysFileMapper.selectById(fileId);
        if (file == null) {
            return R.fail("文件不存在");
        }
        return R.ok(ocrService.extractText(file.getFilePath()));
    }

    /**
     * AI 生成资料简介（POST /ai/text/intro，需登录）<br>
     * 参数 {title,year,category,description}，按字段生成著录简介。
     */
    @PostMapping("/text/intro")
    public R<String> generateIntro(@RequestBody Map<String, String> fields) {
        return R.ok(aiTextService.generateIntro(fields));
    }

    /**
     * AI 生成摘要（POST /ai/text/summary，需登录）<br>
     * 参数 {content}：原始文本，返回压缩摘要。
     */
    @PostMapping("/text/summary")
    public R<String> generateSummary(@RequestBody Map<String, String> body) {
        return R.ok(aiTextService.generateSummary(body.get("content")));
    }
}
