package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 意向需求存档 */
@Data
@TableName("pm_requirement")
public class PmRequirement {

    /** 状态: 待评估 / 已采纳 / 已归档 */
    public static final String STATUS_NEW = "NEW";

    public static final String STATUS_ADOPTED = "ADOPTED";
    public static final String STATUS_ARCHIVED = "ARCHIVED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 提出部门（dept） */
    private String dept;

    /** 需求标题（title） */
    private String title;

    /** 需求内容（content） */
    private String content;

    /** 特色亮点（highlight） */
    private String highlight;

    /** 状态: NEW待评估/ADOPTED已采纳/ARCHIVED已归档（status） */
    private String status;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
