package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预算归档文件列表项视图
 */
@Data
public class BudgetFileVO {

    /** 主键（id） */
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 预算科目ID（item_id） */
    private Long itemId;

    /** 文件ID（file_id） */
    private Long fileId;

    /** 文件类别(凭证/合同/发票等)（file_kind） */
    private String fileKind;

    /** 原始文件名(联 sys_file) */
    private String fileName;

    /** 访问URL(联 sys_file) */
    private String fileUrl;

    /** 上传时间(联 sys_file.create_time) */
    private LocalDateTime createTime;
}
