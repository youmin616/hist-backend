package com.nhyz.xsg.entity.po;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

/** 可视化页面历史版本，保留每次保存和发布状态变更后的完整 JSON 快照。 */
@Data
@TableName("portal_page_version")
public class PortalPageVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 当前页面ID（portal_page.id）。 */
    private Long pageId;

    /** 页面内的递增版本号。 */
    private Integer versionNo;

    /** 页面区块 JSON 快照。 */
    private String blocksJson;

    /** 多终端配置 JSON 快照。 */
    private String deviceConfigJson;

    /** 快照时的页面状态（page_status）。 */
    private String pageStatus;

    /** 操作类型：INIT/SAVE/PUBLISH/OFFLINE/RESTORE。 */
    private String action;

    /** 操作说明。 */
    private String remark;

    /** 本次操作人ID（operator_id）。 */
    private Long operatorId;

    /** 快照时间。 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
