package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.VisitLog;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface VisitLogMapper extends BaseMapper<VisitLog> {

    Long countByVisitDate(@Param("visitDate") LocalDate visitDate);

    Long countBySectionCodeAndVisitDate(
            @Param("sectionCode") String sectionCode, @Param("visitDate") LocalDate visitDate);

    List<Map<String, Object>> selectVisitTrend(
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<Map<String, Object>> selectHotSections();

    List<Map<String, Object>> selectVisitHours();

    List<VisitLog> selectAllOrderByIdDesc();
}
