package com.nhyz.xsg.service.entity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.nhyz.xsg.entity.po.AiSource;

import java.util.List;

/**
 * AI 采集来源管理接口
 */
public interface AiSourceService extends IService<AiSource> {

    /**
     * 按板块查询采集来源
     *
     * @param sectionCode 板块编码, 可空(空表示查全部)
     * @return 来源列表, 按 id 升序
     */
    List<AiSource> listBySection(String sectionCode);

    /**
     * 新增采集来源(未传状态默认启用)
     *
     * @param source 来源信息, sectionCode/sourceUrl 必填
     * @throws BizException 板块编码或来源URL为空
     */
    void createSource(AiSource source);

    /**
     * 更新采集来源(不允许改所属板块)
     *
     * @param id     来源ID
     * @param source 待更新字段
     * @throws BizException 来源不存在
     */
    void updateSource(Long id, AiSource source);

    /**
     * 删除采集来源
     *
     * @param id 来源ID
     * @throws BizException 来源不存在
     */
    void deleteSource(Long id);
}
