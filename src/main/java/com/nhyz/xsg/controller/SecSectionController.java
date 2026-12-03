package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.SecSectionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
        return R.ok(sectionMapper.selectList(new LambdaQueryWrapper<SecSection>()
                .eq(SecSection::getStatus, 1)
                .orderByAsc(SecSection::getSort)));
    }
}
