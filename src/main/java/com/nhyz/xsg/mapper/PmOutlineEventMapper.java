package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmOutlineEvent;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 方案设计过程事件 Mapper。 */
@Mapper
public interface PmOutlineEventMapper extends BaseMapper<PmOutlineEvent> {

    List<PmOutlineEvent> selectByOutlineId(@Param("outlineId") Long outlineId);

    List<PmOutlineEvent> selectByProjectId(@Param("projectId") Long projectId);
}
