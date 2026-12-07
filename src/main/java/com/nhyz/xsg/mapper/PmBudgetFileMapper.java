package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PmBudgetFile;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PmBudgetFileMapper extends BaseMapper<PmBudgetFile> {

    List<PmBudgetFile> selectByProjectAndItem(
            @Param("projectId") Long projectId, @Param("itemId") Long itemId);

    Long countByItemId(@Param("itemId") Long itemId);

    List<PmBudgetFile> selectByProjectId(@Param("projectId") Long projectId);
}
