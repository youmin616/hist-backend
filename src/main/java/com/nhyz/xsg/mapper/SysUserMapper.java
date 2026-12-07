package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SysUser;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    Page<SysUser> selectPageByCondition(
            Page<SysUser> page,
            @Param("username") String username,
            @Param("status") Integer status);

    Long countByUsername(@Param("username") String username);

    Long countByUsernameExcludeId(
            @Param("username") String username, @Param("excludeId") Long excludeId);

    SysUser selectByUsername(@Param("username") String username);
}
