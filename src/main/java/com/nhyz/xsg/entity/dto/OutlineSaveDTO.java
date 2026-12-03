package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 纲要/设计方向新版本保存请求参数
 */
@Data
public class OutlineSaveDTO {

    /** 项目ID（project_id） */
    private Long projectId;

    /** 文档类型(纲要/设计方向)（doc_type） */
    @NotBlank(message = "文档类型不能为空")
    private String docType;

    /** 标题（title） */
    private String title;

    /** 内容（content） */
    private String content;

    /** 备注（remark） */
    private String remark;
}
