package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 资料库(征集审核通过/AI采用时自动写入) */
@Data
@TableName("lib_material")
public class LibMaterial {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类(图片/视频/文档/荣誉/人物/活动/大事记/案例/校庆)（category） */
    private String category;

    /** 标题（title） */
    private String title;

    /** 描述（description） */
    private String description;

    /** 案例版式（layout_style） */
    private String layoutStyle;

    /** 案例结构说明（structure_desc） */
    private String structureDesc;

    /** 案例亮点（highlights） */
    private String highlights;

    /** 文件ID(sys_file)；编辑时显式传 null 表示移除附件（file_id） */
    @com.baomidou.mybatisplus.annotation.TableField(
            updateStrategy = com.baomidou.mybatisplus.annotation.FieldStrategy.IGNORED)
    private Long fileId;

    /** 标签(逗号分隔)（tags） */
    private String tags;

    /** 所属年份/年代（year） */
    private String year;

    /** 校庆届别(仅校庆分类使用, 如"90周年")（edition） */
    private String edition;

    /** 校庆资料类型: VIDEO影像/DOC文稿/GUEST嘉宾/ACTIVITY活动/RETURN校友返校（anniversary_type） */
    @com.baomidou.mybatisplus.annotation.TableField(
            updateStrategy = com.baomidou.mybatisplus.annotation.FieldStrategy.IGNORED)
    private String anniversaryType;

    /** 来源（source） */
    private String source;

    /** 来源类型(AI采集/人工上传/征集)（source_type） */
    private String sourceType;

    /** 状态（status） */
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
