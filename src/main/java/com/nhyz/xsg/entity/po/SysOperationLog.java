package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 操作日志 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作用户ID（user_id） */
    private Long userId;

    /** 操作用户名（username） */
    private String username;

    /** 所属模块（module） */
    private String module;

    /** 操作描述（description） */
    private String description;

    /** 方法签名（method） */
    private String method;

    /** 请求URL（request_url） */
    private String requestUrl;

    /** 请求IP（request_ip） */
    private String requestIp;

    /** 请求参数（params） */
    private String params;

    /** 耗时(毫秒)（cost_ms） */
    private Long costMs;

    /** 状态: 1成功 0失败（status） */
    private Integer status;

    /** 异常信息（error_msg） */
    private String errorMsg;

    /** 上一条链内日志的SHA256；首条或历史日志为空（prev_hash） */
    private String prevHash;

    /** 本日志内容的SHA256；历史空值表示未纳入链（log_hash） */
    private String logHash;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
