package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.entity.po.SysFile;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

@Mapper
public interface SysFileMapper extends BaseMapper<SysFile> {

    Page<SysFile> selectPageOrderByIdDesc(Page<SysFile> page);

    List<SysFile> selectByFileUrls(@Param("fileUrls") Collection<String> fileUrls);
}
