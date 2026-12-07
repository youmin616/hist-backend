package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmOutlineDoc;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmOutlineDocMapper extends BaseMapper<PmOutlineDoc> {

    List<PmOutlineDoc> selectVersions(
            @Param("projectId") Long projectId, @Param("docType") String docType);

    PmOutlineDoc selectLatestVersion(
            @Param("projectId") Long projectId, @Param("docType") String docType);

    List<PmOutlineDoc> selectReviewingByProjectId(@Param("projectId") Long projectId);

    Long countByProjectId(@Param("projectId") Long projectId);

    List<PmOutlineDoc> selectByProjectId(@Param("projectId") Long projectId);
}
