package com.nhyz.xsg.entity.dto;

import lombok.Data;

/** 工单流程动作：说明与可选附件同时进入事件时间线。 */
@Data
public class OpsTicketActionDTO {
    /** 操作说明 */
    private String description;
    /** 可选附件文件ID */
    private Long fileId;
}
