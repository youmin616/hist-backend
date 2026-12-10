package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.LibMaterial;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface LibMaterialMapper extends BaseMapper<LibMaterial> {

    Page<LibMaterial> selectPageByCondition(
            Page<LibMaterial> page,
            @Param("category") String category,
            @Param("title") String title,
            @Param("year") String year,
            @Param("sourceType") String sourceType,
            @Param("anniversaryType") String anniversaryType,
            @Param("source") String source,
            @Param("layoutStyle") String layoutStyle,
            @Param("highlights") String highlights);

    List<LibMaterial> selectByKeyword(@Param("keyword") String keyword, @Param("limit") int limit);

    List<Map<String, Object>> selectCategoryCounts();
}
