package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 板块
 */
@Data
@TableName("sec_section")
public class SecSection {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 板块编码(唯一)（code） */
    private String code;

    /** 板块名称（name） */
    private String name;

    /** 板块图标(emoji)（icon） */
    private String icon;

    /** 展馆导览中的板块简介（intro） */
    private String intro;

    /** 排序（sort） */
    private Integer sort;

    /** 状态: 1启用 0停用（status） */
    private Integer status;
}
