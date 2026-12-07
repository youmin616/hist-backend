package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.OpsTicket;

import org.apache.ibatis.annotations.Mapper;

/** 运维工单 Mapper。 */
@Mapper
public interface OpsTicketMapper extends BaseMapper<OpsTicket> {

    com.baomidou.mybatisplus.extension.plugins.pagination.Page<OpsTicket> selectPageByCondition(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<OpsTicket> page,
            @org.apache.ibatis.annotations.Param("keyword") String keyword,
            @org.apache.ibatis.annotations.Param("ticketType") String ticketType,
            @org.apache.ibatis.annotations.Param("ticketLevel") Integer ticketLevel,
            @org.apache.ibatis.annotations.Param("status") String status);
}
