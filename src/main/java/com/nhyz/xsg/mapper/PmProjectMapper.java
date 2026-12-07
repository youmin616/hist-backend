package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.PmProject;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmProjectMapper extends BaseMapper<PmProject> {

    PmProject selectFirstVisible(@Param("projectIds") List<Long> projectIds);

    Page<PmProject> selectVisiblePage(
            Page<PmProject> page,
            @Param("projectIds") List<Long> projectIds,
            @Param("name") String name,
            @Param("status") String status);

    PmProject selectFirstByIdAsc();
}
