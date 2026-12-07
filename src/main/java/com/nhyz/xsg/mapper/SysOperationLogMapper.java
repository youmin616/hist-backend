package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SysOperationLog;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface SysOperationLogMapper extends BaseMapper<SysOperationLog> {

    Page<SysOperationLog> selectPageByCondition(
            Page<SysOperationLog> page,
            @Param("username") String username,
            @Param("module") String module);

    SysOperationLog selectLatestHashed();

    List<SysOperationLog> selectAllOrderById();

    List<Map<String, Object>> selectUpdateStatsByUser(
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    List<Map<String, Object>> selectUpdateStatsByMonth(
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
