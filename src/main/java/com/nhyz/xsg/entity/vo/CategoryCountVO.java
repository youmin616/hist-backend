package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 资料库分类统计视图
 */
@Data
public class CategoryCountVO {

    /** 分类（category） */
    private String category;

    /** 该分类下资料条数 */
    private Long count;
}
