package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文件
 */
@Data
@TableName("sys_file")
public class SysFile {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 原始文件名（original_name） */
    private String originalName;

    /** 存储文件名（file_name） */
    private String fileName;

    /** 磁盘存储路径（file_path） */
    private String filePath;

    /** 访问URL（file_url） */
    private String fileUrl;

    /** 文件大小(字节)（file_size） */
    private Long fileSize;

    /** MIME类型（content_type） */
    private String contentType;

    /** 业务类型（biz_type） */
    private String bizType;

    /** 上传人ID（uploader_id） */
    private Long uploaderId;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
