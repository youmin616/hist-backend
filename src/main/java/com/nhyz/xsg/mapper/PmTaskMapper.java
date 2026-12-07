package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmTask;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface PmTaskMapper extends BaseMapper<PmTask> {

    Long countOverdue(
            @Param("excludedStatus") String excludedStatus,
            @Param("currentDate") LocalDate currentDate);

    List<PmTask> selectVisibleTasks(
            @Param("projectIds") List<Long> projectIds,
            @Param("status") String status,
            @Param("onlyUnfinished") boolean onlyUnfinished,
            @Param("assigneeId") Long assigneeId);

    List<PmTask> selectRelatedTasks(
            @Param("projectId") Long projectId,
            @Param("status") String status,
            @Param("assigneeId") Long assigneeId,
            @Param("userId") Long userId);

    List<PmTask> selectGanttTasks(@Param("projectId") Long projectId);

    List<PmTask> selectUnfinishedRelatedTasks(
            @Param("projectId") Long projectId, @Param("userId") Long userId);

    List<Map<String, Object>> countGroupByProject(
            @Param("projectIds") List<Long> projectIds, @Param("status") String status);

    Long countByProjectId(@Param("projectId") Long projectId);

    Long countByProjectIdAndStatus(
            @Param("projectId") Long projectId, @Param("status") String status);

    List<Long> selectIdsByProjectId(@Param("projectId") Long projectId);

    int advanceStartedTasks(@Param("currentDate") LocalDate currentDate);
}
