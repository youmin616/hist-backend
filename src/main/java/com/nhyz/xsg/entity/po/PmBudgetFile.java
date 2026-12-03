package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 预算归档文件
 */
@Data
@TableName("pm_budget_file")
public class PmBudgetFile {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目ID（project_id） */
    private Long projectId;

    /** 预算科目ID（item_id） */
    private Long itemId;

    /** 文件ID(sys_file)（file_id） */
    private Long fileId;

    /** 文件类别(凭证/合同/发票等)（file_kind） */
    private String fileKind;
}
