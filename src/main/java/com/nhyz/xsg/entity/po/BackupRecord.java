package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备份记录
 */
@Data
@TableName("backup_record")
public class BackupRecord {

    /** 类型: DAILY日 / MONTHLY月 / MANUAL手动 */
    public static final String TYPE_DAILY = "DAILY";
    public static final String TYPE_MONTHLY = "MONTHLY";
    public static final String TYPE_MANUAL = "MANUAL";

    /** 状态: SUCCESS / FAIL */
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAIL = "FAIL";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 备份文件名（file_name） */
    private String fileName;

    /** 备份文件路径（file_path） */
    private String filePath;

    /** 文件大小(字节)（file_size） */
    private Long fileSize;

    /** 备份类型: DAILY日/MONTHLY月/MANUAL手动（backup_type） */
    private String backupType;

    /** 状态: SUCCESS/FAIL（status） */
    private String status;

    /** 备注/错误信息（message） */
    private String message;

    /** 创建时间（create_time） */
    private LocalDateTime createTime;
}
