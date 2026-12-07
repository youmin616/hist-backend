package com.nhyz.xsg.entity.dto;

import lombok.Data;

/** 资料简介辅助生成参数。 */
@Data
public class TextIntroDTO {

    /** 资料标题（title） */
    private String title;

    /** 所属年份或年代（year） */
    private String year;

    /** 资料分类（category） */
    private String category;

    /** 已有描述，供生成时参考（description） */
    private String description;
}
