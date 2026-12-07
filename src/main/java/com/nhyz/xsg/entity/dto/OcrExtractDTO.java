package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

/** OCR 识别请求参数。 */
@Data
public class OcrExtractDTO {

    /** 待识别图片或扫描件文件ID（fileId） */
    @NotNull(message = "文件ID不能为空")
    private Long fileId;
}
