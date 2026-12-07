package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 纲要附件(方案文件/效果图/说明文档/施工图) */
@Data
@TableName("pm_outline_file")
public class PmOutlineFile {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 纲要文档ID（outline_id） */
    private Long outlineId;

    /** 文件ID(sys_file)（file_id） */
    private Long fileId;

    /** 附件类别: PLAN方案文件/EFFECT效果图/DESC说明文档/CONSTRUCTION施工图（file_kind） */
    private String fileKind;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
