package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.OpsTicketEvent;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 运维工单事件 Mapper。 */
@Mapper
public interface OpsTicketEventMapper extends BaseMapper<OpsTicketEvent> {

    List<OpsTicketEvent> selectByTicketIdOrderByTime(@Param("ticketId") Long ticketId);
}
