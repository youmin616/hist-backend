package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.SecContentVersion;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SecContentVersionMapper extends BaseMapper<SecContentVersion> {

    List<SecContentVersion> selectByContentId(@Param("contentId") Long contentId);

    Integer selectLatestVersionNo(@Param("contentId") Long contentId);
}
