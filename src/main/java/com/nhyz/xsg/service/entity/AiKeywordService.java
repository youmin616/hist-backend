package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.AiKeyword;

import java.util.List;

/**
 * AI 采集关键词管理接口
 */
public interface AiKeywordService extends IService<AiKeyword> {

    /**
     * 按板块查询关键词
     *
     * @param sectionCode 板块编码, 可空(空表示查全部)
     * @return 关键词列表, 按 id 升序
     */
    List<AiKeyword> listBySection(String sectionCode);

    /**
     * 新增关键词(同板块同词去重, 默认启用)
     *
     * @param keyword 关键词, sectionCode/keyword 必填
     * @throws BizException 板块编码或关键词为空 / 该板块下关键词已存在
     */
    void createKeyword(AiKeyword keyword);

    /**
     * 更新关键词(仅更新非空字段: 词内容/状态)
     *
     * @param id      关键词ID
     * @param keyword 待更新字段
     * @throws BizException 关键词不存在
     */
    void updateKeyword(Long id, AiKeyword keyword);

    /**
     * 删除关键词
     *
     * @param id 关键词ID
     * @throws BizException 关键词不存在
     */
    void deleteKeyword(Long id);
}
