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
        validate(source);
        Long duplicate = count(new LambdaQueryWrapper<AiSource>()
                .eq(AiSource::getSectionCode, source.getSectionCode())
                .eq(AiSource::getSourceUrl, source.getSourceUrl().trim()));
        if (duplicate != null && duplicate > 0) {
            throw new BizException("该板块下已存在相同来源地址");
        }
        source.setId(null);
        source.setSourceName(source.getSourceName().trim());
        source.setSourceUrl(source.getSourceUrl().trim());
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
        validate(source);
        source.setId(id);
        source.setSourceName(source.getSourceName().trim());
        source.setSourceUrl(source.getSourceUrl().trim());
        // 置空所属板块, 不允许通过更新接口变更板块归属
        source.setSectionCode(null);
        updateById(source);
    }

    /** 保存前拦截空名称和非法协议，避免无效来源在定时任务中反复报错。 */
    private void validate(AiSource source) {
        if (!StringUtils.hasText(source.getSectionCode()) || !StringUtils.hasText(source.getSourceUrl())
                || !StringUtils.hasText(source.getSourceName())) {
            throw new BizException("板块编码、来源名称和来源URL不能为空");
        }
        try {
            java.net.URI uri = java.net.URI.create(source.getSourceUrl().trim());
            boolean http = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());
            if (!http || uri.getHost() == null) {
                throw new BizException("来源URL必须是包含域名的 HTTP/HTTPS 地址");
            }
        } catch (IllegalArgumentException e) {
            throw new BizException("来源URL格式不正确: " + e.getMessage());
        }
    }

    @Override
    public void deleteSource(Long id) {
        if (getById(id) == null) {
            throw new BizException("来源不存在");
        }
        removeById(id);
    }
}
