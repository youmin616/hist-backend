package com.nhyz.xsg.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 访问时段分布视图
 */
@Data
@AllArgsConstructor
public class HourCountVO {

    /** 小时(0-23) */
    private Integer hour;

    /** 访问量 */
    private Long count;
}
