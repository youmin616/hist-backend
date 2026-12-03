package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 内容置顶设置请求参数
 */
@Data
public class TopDTO {

    /** 是否置顶: 1是 0否（is_top） */
    @NotNull(message = "isTop 不能为空")
    private Integer isTop;
}
