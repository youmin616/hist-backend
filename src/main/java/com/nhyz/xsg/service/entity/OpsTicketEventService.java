package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.OpsTicketEvent;

import java.util.List;

/** 工单事件时间线记录与查询。 */
public interface OpsTicketEventService extends IService<OpsTicketEvent> {

    /** 在工单业务事务内记录事件，操作人与时间由服务端生成。 */
    void record(Long ticketId, String eventType, String title, String description, Long fileId);

    /** 按发生顺序查询指定工单的事件，并补充操作人与附件信息。 */
    List<OpsTicketEvent> listByTicket(Long ticketId);
}
