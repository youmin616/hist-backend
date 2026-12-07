package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.AiKeyword;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiKeywordMapper extends BaseMapper<AiKeyword> {

    List<AiKeyword> selectBySection(@Param("sectionCode") String sectionCode);

    Long countBySectionAndKeyword(
            @Param("sectionCode") String sectionCode,
            @Param("keyword") String keyword,
            @Param("excludeId") Long excludeId);

    List<AiKeyword> selectEnabled();
}
