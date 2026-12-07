package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.PmRequirement;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PmRequirementMapper extends BaseMapper<PmRequirement> {

    Page<PmRequirement> selectPageByProject(
            Page<PmRequirement> page,
            @Param("projectId") Long projectId,
            @Param("status") String status);
}
