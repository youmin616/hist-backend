package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmOutlineFile;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmOutlineFileMapper extends BaseMapper<PmOutlineFile> {

    List<PmOutlineFile> selectByOutlineId(@Param("outlineId") Long outlineId);

    List<PmOutlineFile> selectByOutlineIds(@Param("outlineIds") List<Long> outlineIds);
}
