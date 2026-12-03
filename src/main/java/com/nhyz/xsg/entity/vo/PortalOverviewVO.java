package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 门户总览数据返回视图
 */
@Data
public class PortalOverviewVO {

    /** 已发布内容数 */
    private Long contentCount;

    /** 资料库总数 */
    private Long materialCount;

    /** 捐赠人数(征集审核通过且非匿名去重) */
    private Long donorCount;

    /** 访问总数 */
    private Long visitCount;

    /** 最新发布内容 6 条 */
    private List<LatestItem> latest;

    /** 置顶已发布内容 5 条 */
    private List<TopItem> tops;

    /**
     * 最新发布内容项
     */
    @Data
    public static class LatestItem {
        /** 内容ID（id） */
        private Long id;
        /** 板块编码（section_code） */
        private String sectionCode;
        /** 板块名称(联 sec_section) */
        private String sectionName;
        /** 标题（title） */
        private String title;
        /** 发布时间（publish_time） */
        private LocalDateTime publishTime;
    }

    /**
     * 置顶内容项
     */
    @Data
    public static class TopItem {
        /** 内容ID（id） */
        private Long id;
        /** 板块编码（section_code） */
        private String sectionCode;
        /** 标题（title） */
        private String title;
        /** 封面URL(联 sys_file) */
        private String coverUrl;
        /** 发布时间（publish_time） */
        private LocalDateTime publishTime;
    }
}
