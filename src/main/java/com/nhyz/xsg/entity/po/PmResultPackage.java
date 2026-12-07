package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 成果归档包(按项目打包归档, 锁定不可修改) */
@Data
@TableName("pm_result_package")
public class PmResultPackage {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 成果包标题（title） */
    private String title;

    /** 归档说明（remark） */
    private String remark;

    /** ZIP 文件路径（file_path） */
    private String filePath;

    /** 文件大小(字节)（file_size） */
    private Long fileSize;

    /** 状态(LOCKED已归档锁定)（status） */
    private String status;

    /** 归档人ID（creator_id） */
    private Long creatorId;

    /** 归档时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
