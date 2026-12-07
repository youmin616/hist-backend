package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 收资清单项(分板块收资项与缺项跟踪) */
@Data
@TableName("pm_collect_item")
public class PmCollectItem {

    /** 状态: 缺失 / 已收 */
    public static final String STATUS_MISSING = "MISSING";

    public static final String STATUS_COLLECTED = "COLLECTED";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 已关联的资料ID（material_id） */
    private Long materialId;

    /** 收资项名称（item_name） */
    private String itemName;

    /** 是否必收: 1必收 0选收（required） */
    private Integer required;

    /** 状态: MISSING缺失/COLLECTED已收（status） */
    private String status;

    /** 备注（remark） */
    private String remark;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
