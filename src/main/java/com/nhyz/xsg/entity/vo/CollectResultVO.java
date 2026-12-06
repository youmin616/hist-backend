package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * AI采集结果返回视图
 */
@Data
public class CollectResultVO {

    /** 抓取条数 */
    private Integer fetched;

    /** 新入库条数 */
    private Integer inserted;

    /** 重复跳过条数 */
    private Integer duplicated;

    /** 敏感词过滤条数 */
    private Integer filtered;

    /** 启用来源总数 */
    private Integer sourceCount;

    /** 抓取成功来源数 */
    private Integer sourceSucceeded;

    /** 抓取失败来源数 */
    private Integer sourceFailed;

    /** 本次运行摘要或失败原因 */
    private String message;
}
