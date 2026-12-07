package com.nhyz.xsg.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nhyz.xsg.entity.po.ColSubmissionFile;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ColSubmissionFileMapper extends BaseMapper<ColSubmissionFile> {

    List<Map<String, Object>> selectCountsBySubmissionIds(
            @Param("submissionIds") List<Long> submissionIds);

    List<ColSubmissionFile> selectBySubmissionId(@Param("submissionId") Long submissionId);

    List<ColSubmissionFile> selectBySubmissionIdOrderById(@Param("submissionId") Long submissionId);

    int deleteBySubmissionId(@Param("submissionId") Long submissionId);
}
