package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.ColCampaign;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ColCampaignMapper extends BaseMapper<ColCampaign> {

    Page<ColCampaign> selectPageByCondition(
            Page<ColCampaign> page, @Param("title") String title, @Param("status") String status);
}
