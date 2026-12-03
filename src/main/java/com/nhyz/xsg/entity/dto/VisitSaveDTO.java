package com.nhyz.xsg.entity.dto;

import lombok.Data;

/**
 * 访问上报请求参数
 */
@Data
public class VisitSaveDTO {

    /** 访问页面（page） */
    private String page;

    /** 板块编码（section_code） */
    private String sectionCode;
}
