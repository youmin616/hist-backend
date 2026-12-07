package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.ColSubmission;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface ColSubmissionMapper extends BaseMapper<ColSubmission> {

    Page<ColSubmission> selectPageByCondition(
            Page<ColSubmission> page,
            @Param("campaignId") Long campaignId,
            @Param("status") String status,
            @Param("materialType") String materialType);

    Page<ColSubmission> selectPublicPage(
            Page<ColSubmission> page, @Param("campaignId") Long campaignId);

    Long countByCampaignId(@Param("campaignId") Long campaignId);

    Long countByStatus(@Param("status") String status);

    Long countDonors();

    List<Map<String, Object>> selectSubmissionCountsByCampaignIds(
            @Param("campaignIds") List<Long> campaignIds);

    List<Map<String, Object>> selectDonorCounts();

    List<Map<String, Object>> selectCollectionTrend(
            @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
