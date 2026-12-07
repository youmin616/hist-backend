package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmProjectMember;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmProjectMemberMapper extends BaseMapper<PmProjectMember> {

    List<Long> selectProjectIdsByUserId(@Param("userId") Long userId);

    Long countByProjectIdAndUserId(
            @Param("projectId") Long projectId, @Param("userId") Long userId);

    List<PmProjectMember> selectByProjectIdAndUserId(
            @Param("projectId") Long projectId, @Param("userId") Long userId);

    Long countDirector(@Param("projectId") Long projectId, @Param("userId") Long userId);

    List<PmProjectMember> selectByProjectId(@Param("projectId") Long projectId);

    PmProjectMember selectInitialDirector(@Param("projectId") Long projectId);

    Long countDuplicate(
            @Param("projectId") Long projectId,
            @Param("userId") Long userId,
            @Param("excludeId") Long excludeId);
}
