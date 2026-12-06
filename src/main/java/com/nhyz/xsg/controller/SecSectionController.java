package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.mapper.SecSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 板块管理(后台)
 */
@RestController
@RequestMapping("/sec/section")
@RequiredArgsConstructor
public class SecSectionController {

    private final SecSectionMapper sectionMapper;

    /**
     * 查询启用板块列表（GET /sec/section/list，需登录）<br>
     * 只取 status=1 的启用板块并按 sort 升序，供后台内容管理选择板块。
     */
    @GetMapping("/list")
    public R<List<SecSection>> list() {
        // 普通用户只取启用板块；管理员在板块管理中需要看到并重新启用停用板块。
        boolean all = com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN");
        return R.ok(sectionMapper.selectList(new LambdaQueryWrapper<SecSection>()
                .eq(!all, SecSection::getStatus, 1)
                .orderByAsc(SecSection::getSort)));
    }

    /**
     * 新增板块（POST /sec/section，需登录且仅 ADMIN）<br>
     * code 必须大写字母/数字/下划线，名称与排序号必填，图标可选（预设 emoji）。
     */
    @PostMapping
    @OpLog(value = "新增板块", module = "内容管理")
    public R<SecSection> create(@RequestBody SecSection section) {
        requireAdmin();
        if (!StringUtils.hasText(section.getCode()) || !section.getCode().matches("[A-Z0-9_]+")) {
            throw new BizException("板块编码需为大写字母/数字/下划线组合");
        }
        if (!StringUtils.hasText(section.getName())) {
            throw new BizException("板块名称不能为空");
        }
        Long count = sectionMapper.selectCount(new LambdaQueryWrapper<SecSection>()
                .eq(SecSection::getCode, section.getCode()));
        if (count > 0) {
            throw new BizException("板块编码已存在: " + section.getCode());
        }
        if (section.getStatus() == null) {
            section.setStatus(1);
        }
        if (section.getSort() == null) {
            section.setSort(99);
        }
        section.setId(null);
        sectionMapper.insert(section);
        return R.ok(section);
    }

    /**
     * 修改板块（PUT /sec/section/{id}，需登录且仅 ADMIN）<br>
     * 可修改名称/图标/排序/启用状态，不允许修改编码（保证历史数据一致）。
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改板块", module = "内容管理")
    public R<Void> update(@PathVariable Long id, @RequestBody SecSection section) {
        requireAdmin();
        SecSection exist = sectionMapper.selectById(id);
        if (exist == null) {
            throw new BizException("板块不存在");
        }
        // 编码不可改，防止历史内容关联失效
        section.setCode(null);
        sectionMapper.updateById(section);
        return R.ok();
    }

    /** 板块结构属于全站基础配置，仅超级管理员可修改。 */
    private void requireAdmin() {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可管理板块");
        }
    }
}
