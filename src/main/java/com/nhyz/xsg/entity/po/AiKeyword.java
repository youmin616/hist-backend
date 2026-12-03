package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI探查关键词
 */
@Data
@TableName("ai_keyword")
public class AiKeyword {

    /** 主键（id） */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 板块编码（section_code） */
    private String sectionCode;

    /** 探查关键词（keyword） */
    private String keyword;

    /** 状态: 1启用 0停用（status） */
    private Integer status;
}
