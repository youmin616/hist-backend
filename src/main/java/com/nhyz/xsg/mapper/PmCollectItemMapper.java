package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmCollectItem;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PmCollectItemMapper extends BaseMapper<PmCollectItem> {

    List<PmCollectItem> selectItems(
            @Param("projectId") Long projectId,
            @Param("sectionCode") String sectionCode,
            @Param("status") String status,
            @Param("allowedSectionCodes") List<String> allowedSectionCodes);

    List<Map<String, Object>> selectStats(
            @Param("projectId") Long projectId,
            @Param("allowedSectionCodes") List<String> allowedSectionCodes);

    int clearMaterial(@Param("id") Long id, @Param("status") String status);

    Long countByProjectIdAndSectionCodeAndItemName(
            @Param("projectId") Long projectId,
            @Param("sectionCode") String sectionCode,
            @Param("itemName") String itemName);

    List<PmCollectItem> selectByProjectId(@Param("projectId") Long projectId);
}
