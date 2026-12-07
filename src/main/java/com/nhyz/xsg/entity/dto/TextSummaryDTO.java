package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

/** 内容摘要辅助生成参数。 */
@Data
public class TextSummaryDTO {

    /** 需要提炼摘要的正文（content） */
    @NotBlank(message = "摘要正文不能为空")
    private String content;
}
