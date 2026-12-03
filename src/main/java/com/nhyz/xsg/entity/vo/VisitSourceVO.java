package com.nhyz.xsg.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 访客来源分析视图(设备类型与IP网段分布)
 */
@Data
public class VisitSourceVO {

    /** 设备类型分布(微信内/移动端/PC端) */
    private List<DeviceItem> devices;

    /** IP网段分布(前两段聚合, 前10) */
    private List<IpSegmentItem> ipSegments;

    /**
     * 设备类型计数项
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DeviceItem {
        /** 设备类型(微信内/移动端/PC端) */
        private String device;
        /** 访问量 */
        private Long count;
    }

    /**
     * IP网段计数项
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IpSegmentItem {
        /** 网段标识(如 192.168.*(内网)、127.0.0.1(本机)) */
        private String segment;
        /** 访问量 */
        private Long count;
    }
}
