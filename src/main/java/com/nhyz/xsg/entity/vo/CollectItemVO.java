package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收资清单列表项视图(含板块名称)
 */
@Data
public class CollectItemVO {

    /** 主键（id） */
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 板块名称(联 sec_section) */
    private String sectionName;

    /** 收资项名称（item_name） */
    private String itemName;

    /** 是否必收: 1必收 0选收（required） */
    private Integer required;

    /** 状态: MISSING缺失/COLLECTED已收（status） */
    private String status;

    /** 备注（remark） */
    private String remark;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
