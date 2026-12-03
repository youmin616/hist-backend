package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 任务进度更新请求参数
 */
@Data
public class ProgressDTO {

    /** 进度(0-100; 100自动完成, >0自动进行中)（progress） */
    @NotNull(message = "进度不能为空")
    @Min(value = 0, message = "进度范围为0-100")
    @Max(value = 100, message = "进度范围为0-100")
    private Integer progress;
}
