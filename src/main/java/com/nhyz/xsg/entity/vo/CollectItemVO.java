package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收资清单列表项视图(含板块、关联资料与内容状态)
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

    /** 已关联的资料ID */
    private Long materialId;

    /** 资料标题(联 lib_material) */
    private String materialTitle;

    /** 资料文件访问URL(联 sys_file) */
    private String fileUrl;

    /** 资料自身状态(联 lib_material) */
    private String materialStatus;

    /** 关联板块内容ID；无可靠匹配时为空 */
    private Long contentId;

    /** 关联板块内容真实审核状态；无关联内容时为空 */
    private String contentStatus;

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
