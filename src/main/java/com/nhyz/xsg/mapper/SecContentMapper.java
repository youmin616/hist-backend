package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SecContent;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface SecContentMapper extends BaseMapper<SecContent> {

    Page<SecContent> selectPageByCondition(
            Page<SecContent> page,
            @Param("allowedSectionIds") List<Long> allowedSectionIds,
            @Param("sectionId") Long sectionId,
            @Param("status") String status,
            @Param("contentType") String contentType,
            @Param("title") String title);

    Page<SecContent> selectPublicPage(
            Page<SecContent> page,
            @Param("sectionId") Long sectionId,
            @Param("now") LocalDateTime now);

    Long countPublished();

    Long countPublishedBySectionId(@Param("sectionId") Long sectionId);

    List<SecContent> selectLatestPublished(@Param("limit") int limit);

    List<SecContent> selectTopPublished(@Param("limit") int limit);

    List<SecContent> selectPublishedByKeyword(
            @Param("keyword") String keyword, @Param("limit") int limit);

    List<SecContent> selectBySectionIdsAndTitles(
            @Param("sectionIds") List<Long> sectionIds, @Param("titles") List<String> titles);

    List<Map<String, Object>> selectContentStatusCounts();
}
