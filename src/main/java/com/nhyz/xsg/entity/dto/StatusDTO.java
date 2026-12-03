package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 状态流转请求参数
 */
@Data
public class StatusDTO {

    /** 目标状态（status） */
    @NotBlank(message = "状态不能为空")
    private String status;
}
