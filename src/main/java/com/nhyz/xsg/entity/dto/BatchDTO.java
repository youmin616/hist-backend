package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 内容批量操作请求参数
 */
@Data
public class BatchDTO {

    /** 内容ID列表 */
    @NotEmpty(message = "ids 不能为空")
    private List<Long> ids;

    /** 操作类型: OFFLINE下架 / ARCHIVE归档 / DELETE删除 / MOVE批量改板块 */
    @NotNull(message = "action 不能为空")
    private String action;

    /** 目标板块ID(action=MOVE 时必填) */
    private Long targetSectionId;
}
