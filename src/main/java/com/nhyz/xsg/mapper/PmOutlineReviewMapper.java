package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmOutlineReview;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmOutlineReviewMapper extends BaseMapper<PmOutlineReview> {

    List<PmOutlineReview> selectByOutlineId(@Param("outlineId") Long outlineId);

    List<PmOutlineReview> selectByOutlineIds(@Param("outlineIds") List<Long> outlineIds);
}
