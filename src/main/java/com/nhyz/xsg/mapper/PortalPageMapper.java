package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PortalPage;

import java.util.List;

/** 可视化编辑页面 Mapper */
public interface PortalPageMapper extends BaseMapper<PortalPage> {

    List<PortalPage> selectAllOrderByIdDesc();

    List<PortalPage> selectAllOrdered();
}
