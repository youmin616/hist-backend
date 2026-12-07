package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.SysUserSection;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserSectionMapper extends BaseMapper<SysUserSection> {

    int deleteByUserId(@Param("userId") Long userId);

    List<SysUserSection> selectByUserIds(@Param("userIds") List<Long> userIds);

    Long countByUserIdAndSectionCode(
            @Param("userId") Long userId, @Param("sectionCode") String sectionCode);

    List<SysUserSection> selectByUserId(@Param("userId") Long userId);
}
