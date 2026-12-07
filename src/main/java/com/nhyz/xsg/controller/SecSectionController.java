package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.service.business.SecSectionService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 板块管理(后台) */
@RestController
@RequestMapping("/sec/section")
@RequiredArgsConstructor
public class SecSectionController {

    private final SecSectionService sectionService;

    /**
     * 查询启用板块列表（GET /sec/section/list，需登录）<br>
     * 只取 status=1 的启用板块并按 sort 升序，供后台内容管理选择板块。
     */
    @GetMapping("/list")
    public R<List<SecSection>> list() {
        return R.ok(sectionService.listForCurrentUser());
    }

    /**
     * 新增板块（POST /sec/section，需登录且仅 ADMIN）<br>
     * code 必须大写字母/数字/下划线，名称与排序号必填，图标可选（预设 emoji）。
     */
    @PostMapping
    @OpLog(value = "新增板块", module = "内容管理")
    public R<SecSection> create(@RequestBody SecSection section) {
        return R.ok(sectionService.createSection(section));
    }

    /**
     * 修改板块（PUT /sec/section/{id}，需登录且仅 ADMIN）<br>
     * 可修改名称/图标/排序/启用状态，不允许修改编码（保证历史数据一致）。
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改板块", module = "内容管理")
    public R<Void> update(@PathVariable Long id, @RequestBody SecSection section) {
        sectionService.updateSection(id, section);
        return R.ok();
    }
}
