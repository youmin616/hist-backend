package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.BackupRecord;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BackupRecordMapper extends BaseMapper<BackupRecord> {

    List<BackupRecord> selectAllOrderByIdDesc();

    List<BackupRecord> selectExpired(
            @Param("type") String type, @Param("threshold") LocalDateTime threshold);
}
