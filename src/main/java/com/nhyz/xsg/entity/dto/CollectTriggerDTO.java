package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 手动触发AI采集请求参数
 */
@Data
public class CollectTriggerDTO {

    /** 板块编码（section_code） */
    @NotBlank(message = "板块编码不能为空")
    private String sectionCode;
}
