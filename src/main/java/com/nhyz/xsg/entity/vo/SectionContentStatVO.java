package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 各板块内容统计视图
 */
@Data
public class SectionContentStatVO {

    /** 板块编码（code） */
    private String sectionCode;

    /** 板块名称（name） */
    private String sectionName;

    /** 内容总数 */
    private Long total;

    /** 已发布数 */
    private Long published;

    /** 草稿数 */
    private Long draft;
}
