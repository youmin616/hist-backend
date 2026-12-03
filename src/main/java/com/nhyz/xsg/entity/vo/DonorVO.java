package com.nhyz.xsg.entity.vo;

import lombok.Data;

/**
 * 捐赠人公示项视图
 */
@Data
public class DonorVO {

    /** 捐赠人姓名（contributor_name） */
    private String name;

    /** 捐赠(审核通过)次数 */
    private Long count;
}
