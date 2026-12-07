package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.PortalSetting;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PortalSettingMapper extends BaseMapper<PortalSetting> {

    List<PortalSetting> selectAllOrderById();

    PortalSetting selectBySettingKey(@Param("settingKey") String settingKey);

    Long countBySettingKey(@Param("settingKey") String settingKey);
}
