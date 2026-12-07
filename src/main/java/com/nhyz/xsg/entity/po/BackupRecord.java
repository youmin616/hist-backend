package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 备份记录 */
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

    /** 云端状态：LOCAL 未配置云镜像 / SUCCESS 上传成功 / FAIL 上传失败。 */
    public static final String CLOUD_LOCAL = "LOCAL";

    public static final String CLOUD_SUCCESS = "SUCCESS";
    public static final String CLOUD_FAIL = "FAIL";

    /** 状态: SUCCESS/FAIL（status，仅表示本地备份结果） */
    private String status;

    /** 云对象键（cloud_key）。 */
    private String cloudKey;

    /** 云端状态: LOCAL/SUCCESS/FAIL（cloud_status）。 */
    private String cloudStatus;

    /** 备注/本地或云端错误信息（message） */
    private String message;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
