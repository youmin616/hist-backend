package com.nhyz.xsg.entity.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 公开投稿请求参数
 */
@Data
public class SubmissionSaveDTO {

    /** 征集活动ID（campaign_id） */
    @NotNull(message = "征集活动ID不能为空")
    private Long campaignId;

    /** 投稿人姓名(匿名时可空)（contributor_name） */
    private String contributorName;

    /** 联系方式（contact） */
    private String contact;

    /** 是否匿名: 1是 0否（is_anonymous） */
    private Integer isAnonymous;

    /** 资料类型: IMAGE图片/TEXT文字/VIDEO视频/OBJECT老物件/OTHER其他（material_type） */
    private String materialType;

    /** 资料标题（title） */
    private String title;

    /** 资料描述（description） */
    private String description;

    /** 所属年代（era） */
    private String era;

    /** 附件文件ID列表 */
    private List<Long> fileIds;
}
