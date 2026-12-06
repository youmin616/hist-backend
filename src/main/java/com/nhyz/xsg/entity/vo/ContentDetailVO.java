package com.nhyz.xsg.entity.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 内容详情视图(含正文)
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ContentDetailVO extends ContentVO {

    /** 正文（content） */
    private String content;

    /** 命中词，仅供后台人工复核；公开详情置空后序列化时省略 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String hitWords;
}
