package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 访问统计 */
@Data
@TableName("visit_log")
public class VisitLog {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 访问页面（page） */
    private String page;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 访问IP（ip） */
    private String ip;

    /** User-Agent（user_agent） */
    private String userAgent;

    /** 访问日期（visit_date） */
    private LocalDate visitDate;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
