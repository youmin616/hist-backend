package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmResultPackage;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 成果归档包 Mapper */
@Mapper
public interface PmResultPackageMapper extends BaseMapper<PmResultPackage> {

    List<PmResultPackage> selectByProjectId(@Param("projectId") Long projectId);
}
