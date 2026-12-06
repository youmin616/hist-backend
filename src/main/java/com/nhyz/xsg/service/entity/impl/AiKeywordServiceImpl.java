package com.nhyz.xsg.service.entity.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.entity.po.AiKeyword;
import com.nhyz.xsg.mapper.AiKeywordMapper;
import com.nhyz.xsg.service.entity.AiKeywordService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * AI 采集关键词实现: 关键词按板块隔离, 同板块同词去重, 供采集任务按板块取词检索。
 */
@Service
public class AiKeywordServiceImpl extends ServiceImpl<AiKeywordMapper, AiKeyword>
        implements AiKeywordService {

    @Override
    public List<AiKeyword> listBySection(String sectionCode) {
        return list(new LambdaQueryWrapper<AiKeyword>()
                .eq(StringUtils.hasText(sectionCode), AiKeyword::getSectionCode, sectionCode)
                .orderByAsc(AiKeyword::getId));
    }

    @Override
    public void createKeyword(AiKeyword keyword) {
        if (!StringUtils.hasText(keyword.getSectionCode()) || !StringUtils.hasText(keyword.getKeyword())) {
            throw new BizException("板块编码和关键词不能为空");
        }
        keyword.setKeyword(keyword.getKeyword().trim());
        if (keyword.getKeyword().length() > 30) {
            throw new BizException("关键词不能超过30个字符");
        }
        // 同板块下关键词去重
        Long dup = count(new LambdaQueryWrapper<AiKeyword>()
                .eq(AiKeyword::getSectionCode, keyword.getSectionCode())
                .eq(AiKeyword::getKeyword, keyword.getKeyword()));
        if (dup != null && dup > 0) {
            throw new BizException("该板块下关键词已存在");
        }
        keyword.setId(null);
        keyword.setStatus(1);
        save(keyword);
    }

    @Override
    public void updateKeyword(Long id, AiKeyword keyword) {
        AiKeyword exist = getById(id);
        if (exist == null) {
            throw new BizException("关键词不存在");
        }
        // 仅更新非空字段，同时阻止修改后与其他关键词重复。
        if (StringUtils.hasText(keyword.getKeyword())) {
            String value = keyword.getKeyword().trim();
            if (value.length() > 30) {
                throw new BizException("关键词不能超过30个字符");
            }
            Long duplicate = count(new LambdaQueryWrapper<AiKeyword>()
                    .eq(AiKeyword::getSectionCode, exist.getSectionCode())
                    .eq(AiKeyword::getKeyword, value)
                    .ne(AiKeyword::getId, id));
            if (duplicate != null && duplicate > 0) {
                throw new BizException("该板块下关键词已存在");
            }
            exist.setKeyword(value);
        }
        if (keyword.getStatus() != null) {
            exist.setStatus(keyword.getStatus());
        }
        updateById(exist);
    }

    @Override
    public void deleteKeyword(Long id) {
        if (getById(id) == null) {
            throw new BizException("关键词不存在");
        }
        removeById(id);
    }
}
