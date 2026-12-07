package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 项目 */
@Data
@TableName("pm_project")
public class PmProject {

    /** 状态: PLANNING规划中 / IN_PROGRESS建设中 / COMPLETED已验收 */
    public static final String STATUS_PLANNING = "PLANNING";

    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目名称（name） */
    private String name;

    /** 项目简介（intro） */
    private String intro;

    /** 开始日期（start_date） */
    private LocalDate startDate;

    /** 结束日期（end_date） */
    private LocalDate endDate;

    /** 项目状态: PLANNING规划中/IN_PROGRESS建设中/COMPLETED已验收（status） */
    private String status;

    /** 预算总额（budget_total） */
    private BigDecimal budgetTotal;

    /** 预算审批状态: EDITING编辑中/SUBMITTED待审批/APPROVED已通过（budget_status） */
    private String budgetStatus;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
