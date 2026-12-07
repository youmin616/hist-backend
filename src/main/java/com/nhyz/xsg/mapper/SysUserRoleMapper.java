package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.SysUserRole;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    int deleteByUserId(@Param("userId") Long userId);

    List<SysUserRole> selectByUserIds(@Param("userIds") List<Long> userIds);

    Long countByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);

    List<SysUserRole> selectByUserId(@Param("userId") Long userId);

    List<SysUserRole> selectByRoleId(@Param("roleId") Long roleId);

    int deleteByRoleId(@Param("roleId") Long roleId);
}
