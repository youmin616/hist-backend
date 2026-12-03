package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 投稿附件
 */
@Data
@TableName("col_submission_file")
public class ColSubmissionFile {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 投稿ID（submission_id） */
    private Long submissionId;

    /** 文件ID(sys_file)（file_id） */
    private Long fileId;
}
