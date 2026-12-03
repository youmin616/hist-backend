package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容修改请求参数(仅 DRAFT/OFFLINE 可编辑)
 */
@Data
public class ContentUpdateDTO {

    /** 内容ID（id） */
    @NotNull(message = "内容ID不能为空")
    private Long id;

    /** 标题（title） */
    private String title;

    /** 正文（content） */
    private String content;

    /** 内容类型: ARTICLE图文 / VIDEO视频 / ALBUM图集（content_type） */
    private String contentType;

    /** 封面文件ID（cover_file_id） */
    private Long coverFileId;

    /** 是否置顶: 1是 0否（is_top） */
    private Integer isTop;

    /** 发布时间（publish_time） */
    private LocalDateTime publishTime;

    /** 版本备注(旧内容快照用), 默认"修改" */
    private String remark;
}
