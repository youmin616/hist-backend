package com.nhyz.xsg.service.business;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.dto.OpsTicketActionDTO;
import com.nhyz.xsg.entity.po.OpsTicket;

/** 运维工单登记、SLA与闭环流程服务。 */
public interface OpsTicketService extends IService<OpsTicket> {

    Page<OpsTicket> pageQuery(
            long current,
            long size,
            String keyword,
            String ticketType,
            Integer ticketLevel,
            String status);

    OpsTicket getDetail(Long id);

    OpsTicket createTicket(OpsTicket ticket);

    void respond(Long id, OpsTicketActionDTO action);

    void progress(Long id, OpsTicketActionDTO action);

    void solution(Long id, OpsTicketActionDTO action);

    void resolve(Long id, OpsTicketActionDTO action);

    void confirm(Long id, OpsTicketActionDTO action);

    void archive(Long id, OpsTicketActionDTO action);
}
