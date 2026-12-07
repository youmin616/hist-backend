package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SysRole;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    List<SysRole> selectEnabled();

    Page<SysRole> selectPageByName(Page<SysRole> page, @Param("name") String name);

    Long countByCode(@Param("code") String code);

    Long countByCodeExcludeId(@Param("code") String code, @Param("excludeId") Long excludeId);

    SysRole selectByCode(@Param("code") String code);
}
