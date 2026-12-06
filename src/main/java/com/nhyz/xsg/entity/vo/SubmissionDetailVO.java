package com.nhyz.xsg.entity.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 投稿详情视图(含附件列表)
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SubmissionDetailVO extends SubmissionVO {

    /** 命中词，逗号分隔，仅供后台人工复核 */
    private String hitWords;

    /** 附件列表 */
    private List<FileItem> files;

    /**
     * 附件项
     */
    @Data
    public static class FileItem {
        /** 文件ID（file_id） */
        private Long fileId;
        /** 原始文件名(联 sys_file) */
        private String fileName;
        /** 访问URL(联 sys_file) */
        private String fileUrl;
    }
}
