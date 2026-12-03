package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容创建请求参数
 */
@Data
public class ContentSaveDTO {

    /** 板块ID（section_id） */
    @NotNull(message = "板块ID不能为空")
    private Long sectionId;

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

    /** 发布时间(为空则发布时补当前时间, 设未来即定时发布)（publish_time） */
    private LocalDateTime publishTime;
}
