package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.entity.po.PmProjectMember;
import com.nhyz.xsg.entity.po.SecSection;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface AiMaterialMapper extends BaseMapper<AiMaterial> {

    Page<AiMaterial> selectPageQuery(
            Page<AiMaterial> page,
            @Param("sectionCode") String sectionCode,
            @Param("status") String status,
            @Param("title") String title);

    List<AiMaterial> selectAllOrderByIdDesc();

    Long countCollectedSince(@Param("start") LocalDateTime start);

    Long countByStatus(@Param("status") String status);

    List<Map<String, Object>> selectSectionCounts();

    List<SecSection> selectSectionsByCodes(@Param("codes") List<String> codes);

    SecSection selectSectionByCode(@Param("code") String code);

    Long countProjectMember(@Param("projectId") long projectId, @Param("userId") Long userId);

    List<PmProjectMember> selectProjectMembers(@Param("projectId") long projectId);

    PmProjectMember selectDefaultProjectMember(
            @Param("projectId") long projectId,
            @Param("duty") String duty,
            @Param("sectionCode") String sectionCode);
}
