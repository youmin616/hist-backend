package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 项目团队成员列表项视图(含成员姓名/板块名称)
 */
@Data
public class PmProjectMemberVO {

    /** 主键（id） */
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 成员用户ID（user_id） */
    private Long userId;

    /** 成员昵称(联 sys_user.nickname) */
    private String userName;

    /** 岗位: DIRECTOR总负责人/TECH技术负责人/PLAN策划负责人/DATA资料负责人/SECTION板块专项负责人（duty） */
    private String duty;

    /** 权限(BUDGET预算管理/OUTLINE纲要设计/TASK任务督办/REVIEW方案审核)（permission） */
    private String permission;

    /** 板块编码(板块专项负责人时填写)（section_code） */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 备注（remark） */
    private String remark;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
