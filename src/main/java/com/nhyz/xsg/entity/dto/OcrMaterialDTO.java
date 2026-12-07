package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

/** 人工校正后的 OCR 结果入素材池参数。 */
@Data
public class OcrMaterialDTO {

    /** 原始图片或扫描件文件ID（fileId） */
    @NotNull(message = "原始文件ID不能为空")
    private Long fileId;

    /** 资料标题；为空时由后端生成默认标题（title） */
    private String title;

    /** 所属板块编码（sectionCode） */
    @NotBlank(message = "所属板块不能为空")
    private String sectionCode;

    /** 人工校正后的识别正文（content） */
    @NotBlank(message = "识别正文不能为空")
    private String content;
}
