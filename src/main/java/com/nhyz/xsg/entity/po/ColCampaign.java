package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 征集活动 */
@Data
@TableName("col_campaign")
public class ColCampaign {

    /** 状态: DRAFT草稿 / PUBLISHED征集中 / OFFLINE已下线 */
    public static final String STATUS_DRAFT = "DRAFT";

    public static final String STATUS_PUBLISHED = "PUBLISHED";
    public static final String STATUS_OFFLINE = "OFFLINE";

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动标题（title） */
    private String title;

    /** 活动说明（content） */
    private String content;

    /** 封面文件ID（cover_file_id） */
    private Long coverFileId;

    /** 开始时间（start_time） */
    private LocalDateTime startTime;

    /** 结束时间（end_time） */
    private LocalDateTime endTime;

    /** 状态: DRAFT草稿/PUBLISHED征集中/OFFLINE已下线（status） */
    private String status;

    /** 浏览次数（view_count） */
    private Integer viewCount;

    /** 创建时间（create_time） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（update_time） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除: 1已删除 0正常（deleted） */
    @TableLogic private Integer deleted;
}
