package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 资料库列表项视图(含文件URL) */
@Data
public class LibMaterialVO {

    /** 主键（id） */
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

    /** 文件ID（file_id） */
    private Long fileId;

    /** 文件访问URL(联 sys_file) */
    private String fileUrl;

    /** 云镜像状态: LOCAL/SUCCESS/FAIL（非数据库字段） */
    private String cloudStatus;

    /** 标签(逗号分隔)（tags） */
    private String tags;

    /** 所属年份/年代（year） */
    private String year;

    /** 校庆届别(仅校庆分类使用, 如"90周年")（edition） */
    private String edition;

    /** 校庆资料类型（anniversary_type） */
    private String anniversaryType;

    /** 来源（source） */
    private String source;

    /** 来源类型(AI采集/人工上传/征集)（source_type） */
    private String sourceType;

    /** 状态（status；公开详情置空后不序列化） */
    @com.fasterxml.jackson.annotation.JsonInclude(
            com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
    private String status;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
