package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PortalPageVersion;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PortalPageVersionMapper extends BaseMapper<PortalPageVersion> {

    List<PortalPageVersion> selectSummariesByPageId(@Param("pageId") Long pageId);

    Integer selectLatestVersionNo(@Param("pageId") Long pageId);

    List<PortalPageVersion> selectAllOrdered();
}
