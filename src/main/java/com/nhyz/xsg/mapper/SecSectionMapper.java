package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.SecSection;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SecSectionMapper extends BaseMapper<SecSection> {

    List<SecSection> selectByCodes(@Param("codes") List<String> codes);

    SecSection selectByCode(@Param("code") String code);

    List<SecSection> selectAllOrderBySort();

    List<SecSection> selectByStatus(@Param("status") Integer status);
}
