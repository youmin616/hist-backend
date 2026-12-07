package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.AiCollectLog;
import com.nhyz.xsg.entity.po.SecSection;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AiCollectLogMapper extends BaseMapper<AiCollectLog> {

    Page<AiCollectLog> selectPageOrderByIdDesc(Page<AiCollectLog> page);

    List<SecSection> selectSectionsByCodes(@Param("codes") List<String> codes);
}
