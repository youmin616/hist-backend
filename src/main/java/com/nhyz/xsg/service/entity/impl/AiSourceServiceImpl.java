package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.mapper.AiSourceMapper;
import com.nhyz.xsg.service.entity.AiSourceService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * AI 采集来源实现: 来源 URL 按板块隔离维护, 更新时不允许改所属板块,
 * 防止历史采集素材与来源的板块归属错乱。
 */
@Service
public class AiSourceServiceImpl extends ServiceImpl<AiSourceMapper, AiSource>
        implements AiSourceService {

    @Override
    public List<AiSource> listBySection(String sectionCode) {
        return list(new LambdaQueryWrapper<AiSource>()
                .eq(StringUtils.hasText(sectionCode), AiSource::getSectionCode, sectionCode)
                .orderByAsc(AiSource::getId));
    }

    @Override
    public void createSource(AiSource source) {
        if (!StringUtils.hasText(source.getSectionCode()) || !StringUtils.hasText(source.getSourceUrl())) {
            throw new BizException("板块编码和来源URL不能为空");
        }
        source.setId(null);
        if (source.getStatus() == null) {
            source.setStatus(1);
        }
        save(source);
    }

    @Override
    public void updateSource(Long id, AiSource source) {
        AiSource exist = getById(id);
        if (exist == null) {
            throw new BizException("来源不存在");
        }
        source.setId(id);
        // 置空所属板块, 不允许通过更新接口变更板块归属
        source.setSectionCode(null);
        updateById(source);
    }

    @Override
    public void deleteSource(Long id) {
        if (getById(id) == null) {
            throw new BizException("来源不存在");
        }
        removeById(id);
    }
}
