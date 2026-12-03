package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 纲要附件视图(联 sys_file 取文件名与URL)
 */
@Data
public class OutlineFileVO {

    /** 主键（id） */
    private Long id;

    /** 纲要文档ID（outline_id） */
    private Long outlineId;

    /** 文件ID（file_id） */
    private Long fileId;

    /** 附件类别: PLAN方案文件/EFFECT效果图/DESC说明文档（file_kind） */
    private String fileKind;

    /** 原始文件名(联 sys_file) */
    private String fileName;

    /** 访问URL(联 sys_file) */
    private String fileUrl;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
