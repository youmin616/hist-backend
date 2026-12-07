package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmBudgetItem;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PmBudgetItemMapper extends BaseMapper<PmBudgetItem> {

    List<PmBudgetItem> selectTreeByProjectId(@Param("projectId") Long projectId);

    List<PmBudgetItem> selectByProjectId(@Param("projectId") Long projectId);

    List<PmBudgetItem> selectPendingByProjectId(@Param("projectId") Long projectId);

    Long countByParentId(@Param("parentId") Long parentId);

    Long countByProjectId(@Param("projectId") Long projectId);

    List<Map<String, Object>> sumUsedByProjectIds(@Param("projectIds") List<Long> projectIds);
}
