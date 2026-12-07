package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 可视化编辑页面（拖拽编辑器：图文/视频/时间轴/荣誉墙/校友名录区块） */
@Data
@TableName("portal_page")
public class PortalPage {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 页面名称（name） */
    private String name;

    /** 所属板块（section_code） */
    private String sectionCode;

    /** 页面区块JSON（blocks_json） */
    private String blocksJson;

    /** 多终端配置JSON：PC/手机/平板/LED/触控屏各自的列数、字号、间距与启用状态（device_config_json） */
    private String deviceConfigJson;

    /** 状态(DRAFT草稿/PUBLISHED已发布/OFFLINE已下架)（status） */
    private String status;

    /** 发布时间（publish_time） */
    private LocalDateTime publishTime;

    /** 创建人ID（creator_id） */
    private Long creatorId;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
