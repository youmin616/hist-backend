package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 热门板块访问统计视图
 */
@Data
public class HotSectionVO {

    /** 板块编码(无板块访问记为 HOME)（section_code） */
    private String sectionCode;

    /** 板块名称(HOME 显示"首页/其它") */
    private String sectionName;

    /** 访问量 */
    private Long count;
}
