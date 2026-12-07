package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 项目团队成员(岗位架构) */
@Data
@TableName("pm_project_member")
public class PmProjectMember {

    /** 岗位: 总负责人/技术负责人/策划负责人/资料负责人/板块专项负责人 */
    public static final String DUTY_DIRECTOR = "DIRECTOR";

    public static final String DUTY_TECH = "TECH";
    public static final String DUTY_PLAN = "PLAN";
    public static final String DUTY_DATA = "DATA";
    public static final String DUTY_SECTION = "SECTION";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 成员用户ID（user_id） */
    private Long userId;

    /** 岗位: DIRECTOR总负责人/TECH技术负责人/PLAN策划负责人/DATA资料负责人/SECTION板块专项负责人（duty） */
    private String duty;

    /** 权限(BUDGET预算管理/OUTLINE纲要设计/TASK任务督办/REVIEW方案审核)（permission） */
    private String permission;

    /** 板块编码(板块专项负责人时填写)（section_code） */
    private String sectionCode;

    /** 备注（remark） */
    private String remark;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
