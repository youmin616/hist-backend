package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.PmWorkLog;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmWorkLogMapper extends BaseMapper<PmWorkLog> {

    int deleteByTaskId(@Param("taskId") Long taskId);

    Long countByTaskIds(@Param("taskIds") List<Long> taskIds);

    Page<PmWorkLog> selectPageByTaskIds(
            Page<PmWorkLog> page,
            @Param("taskIds") List<Long> taskIds,
            @Param("userId") Long userId);
}
