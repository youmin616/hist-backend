package com.nhyz.xsg.entity.vo;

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
}
