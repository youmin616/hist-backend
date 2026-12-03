package com.nhyz.xsg.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 按日访问计数视图
 */
@Data
@AllArgsConstructor
public class DateCountVO {

    /** 日期(yyyy-MM-dd) */
    private String date;

    /** 访问量 */
    private Long count;
}
