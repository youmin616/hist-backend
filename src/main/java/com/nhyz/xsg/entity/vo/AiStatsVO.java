package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.util.List;

/**
 * AI采集统计返回视图
 */
@Data
public class AiStatsVO {

    /** 今日采集条数(按 collected_at) */
    private Long todayCount;

    /** 近7天采集条数 */
    private Long weekCount;

    /** 近30天采集条数 */
    private Long monthCount;

    /** 待审核素材数 */
    private Long pendingCount;

    /** 已采用素材数 */
    private Long adoptedCount;

    /** 已废弃素材数 */
    private Long discardedCount;

    /** 分板块统计 */
    private List<SectionCount> bySection;

    /**
     * 分板块计数
     */
    @Data
    public static class SectionCount {
        /** 板块编码（section_code） */
        private String sectionCode;
        /** 板块名称(联 sec_section) */
        private String sectionName;
        /** 素材条数 */
        private Long count;
    }
}
