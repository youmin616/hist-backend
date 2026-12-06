package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 操作日志完整性校验结果。
 */
@Data
public class LogIntegrityVO {

    /** 日志总数，包含历史未入链日志 */
    private long total;

    /** 本次校验通过的链内日志数 */
    private long valid;

    /** log_hash 为空的历史日志数，不计为篡改 */
    private long legacyCount;

    /** 首个异常日志ID；未发现异常时为空 */
    private Long firstInvalidId;

    /** 校验结论或首个异常原因 */
    private String message;
}
