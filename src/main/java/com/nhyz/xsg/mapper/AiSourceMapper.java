package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.AiSource;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiSourceMapper extends BaseMapper<AiSource> {

    List<AiSource> selectBySection(@Param("sectionCode") String sectionCode);

    Long countBySectionAndUrl(
            @Param("sectionCode") String sectionCode, @Param("sourceUrl") String sourceUrl);

    List<AiSource> selectEnabledForCollect(
            @Param("sectionCode") String sectionCode, @Param("allSections") boolean allSections);
}
