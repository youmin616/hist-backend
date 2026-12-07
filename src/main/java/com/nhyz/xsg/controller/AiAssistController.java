package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.OcrExtractDTO;
import com.nhyz.xsg.entity.dto.OcrMaterialDTO;
import com.nhyz.xsg.entity.dto.TextIntroDTO;
import com.nhyz.xsg.entity.dto.TextSummaryDTO;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.SysFile;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.business.AiTextService;
import com.nhyz.xsg.service.business.NerExtractService;
import com.nhyz.xsg.service.business.OcrService;
import com.nhyz.xsg.service.entity.AiMaterialService;
import com.nhyz.xsg.service.entity.SysFileService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/** OCR 识别、识别结果入待审池与 AI 辅助生成接口。 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiAssistController extends AiBaseController {

    private final OcrService ocrService;
    private final AiTextService aiTextService;
    private final SysFileService sysFileService;
    private final AiMaterialService materialService;
    private final NerExtractService nerExtractService;

    /** 对 sys_file 中的图片或 PDF 执行真实 OCR，返回可编辑文本。 */
    @OpLog(value = "OCR 图片与扫描件识别", module = "AI探查")
    @PostMapping("/ocr/extract")
    public R<String> ocrExtract(@Valid @RequestBody OcrExtractDTO dto) {
        requireMaterialRole();
        SysFile file = sysFileService.getById(dto.getFileId());
        if (file == null) {
            throw new BizException("文件不存在");
        }
        String text = ocrService.extractText(file.getFilePath());
        if (!StringUtils.hasText(text)) {
            throw new BizException("未识别出有效文字，请尝试更清晰的图片或扫描件");
        }
        return R.ok(text);
    }

    /** 将人工确认后的 OCR 文本送入素材待审池，继续使用原有审核和转内容流程。 */
    @OpLog(value = "OCR 结果送入素材池", module = "AI探查")
    @PostMapping("/ocr/to-material")
    public R<Long> toMaterial(@Valid @RequestBody OcrMaterialDTO dto) {
        requireMaterialRole();
        String title = StringUtils.hasText(dto.getTitle()) ? dto.getTitle().trim() : "OCR 识别史料";
        SysFile file = sysFileService.getById(dto.getFileId());
        if (file == null) {
            throw new BizException("原始图片或扫描件不存在，请重新上传");
        }
        AiMaterial material = new AiMaterial();
        material.setTitle(title);
        material.setSectionCode(dto.getSectionCode().trim());
        material.setContent(dto.getContent().trim());
        material.setSummary(aiTextService.generateSummary(dto.getContent()));
        material.setAiTags("OCR识别,图片扫描资料");
        material.setSourceName("本地 OCR 识别");
        material.setFileId(dto.getFileId());
        material.setSourceUrl(file.getFileUrl());
        material.setPersons(String.join(",", nerExtractService.extractPersons(dto.getContent())));
        material.setEvents(String.join(",", nerExtractService.extractEvents(dto.getContent())));
        material.setYears(
                String.join(
                        ",",
                        nerExtractService.extractYears(dto.getContent()).stream()
                                .map(String::valueOf)
                                .toList()));
        material.setStatus(AiMaterial.STATUS_PENDING);
        material.setCollectedAt(LocalDateTime.now());
        materialService.autoAssign(material);
        materialService.save(material);
        return R.ok(material.getId());
    }

    /** AI 生成资料简介；未配置大模型时使用本地规则生成。 */
    @PostMapping("/text/intro")
    public R<String> generateIntro(@Valid @RequestBody TextIntroDTO dto) {
        requireTextRole();
        java.util.Map<String, String> fields = new java.util.HashMap<>();
        fields.put("title", dto.getTitle());
        fields.put("year", dto.getYear());
        fields.put("category", dto.getCategory());
        fields.put("description", dto.getDescription());
        return R.ok(aiTextService.generateIntro(fields));
    }

    /** AI 生成摘要；未配置大模型时使用本地规则生成。 */
    @PostMapping("/text/summary")
    public R<String> generateSummary(@Valid @RequestBody TextSummaryDTO dto) {
        requireTextRole();
        return R.ok(aiTextService.generateSummary(dto.getContent()));
    }
}
