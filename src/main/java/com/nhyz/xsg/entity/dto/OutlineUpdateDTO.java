package com.nhyz.xsg.entity.dto;

import lombok.Data;

/**
 * 纲要内容编辑请求参数(仅 DRAFT 状态)
 */
@Data
public class OutlineUpdateDTO {

    /** 标题（title） */
    private String title;

    /** 内容（content） */
    private String content;

    /** 备注（remark） */
    private String remark;
}
