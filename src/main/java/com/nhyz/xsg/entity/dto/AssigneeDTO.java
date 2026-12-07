package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;

import lombok.Data;

/** AI 素材负责人改派参数。 */
@Data
public class AssigneeDTO {

    /** 新负责人用户ID（assigneeId） */
    @NotNull(message = "被改派人不能为空")
    private Long assigneeId;
}
