package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 内容版本还原请求参数
 */
@Data
public class RestoreDTO {

    /** 目标版本ID(sec_content_version 主键) */
    @NotNull(message = "versionId 不能为空")
    private Long versionId;
}
