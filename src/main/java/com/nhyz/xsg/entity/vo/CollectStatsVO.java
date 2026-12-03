package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 收资缺项统计视图(按板块聚合)
 */
@Data
public class CollectStatsVO {

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 收资项总数 */
    private Long total;

    /** 已收数量 */
    private Long collected;

    /** 缺失数量 */
    private Long missing;
}
