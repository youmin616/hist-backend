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
}
