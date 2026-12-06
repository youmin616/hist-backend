package com.nhyz.xsg.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成果归档包返回视图
 */
@Data
public class ResultPackageVO {

    /** 主键 */
    private Long id;

    /** 项目ID */
    private Long projectId;

    /** 成果包标题 */
    private String title;

    /** 归档说明 */
    private String remark;

    /** 文件大小(字节) */
    private Long fileSize;

    /** 状态(LOCKED已归档锁定) */
    private String status;

    /** 从 ZIP 内归档内容清单读取的内容摘要，无需新增数据库字段。 */
    private String contentSummary;

    /** 归档人昵称(联 sys_user) */
    private String creatorName;

    /** 归档时间 */
    private LocalDateTime createTime;
}
