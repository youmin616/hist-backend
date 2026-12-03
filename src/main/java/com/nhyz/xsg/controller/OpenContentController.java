package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SecSection;
import com.nhyz.xsg.mapper.SecSectionMapper;
import com.nhyz.xsg.service.business.SecContentService;
import com.nhyz.xsg.entity.vo.ContentDetailVO;
import com.nhyz.xsg.entity.vo.ContentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公开内容接口(无需登录, /open/**, 供展示前台使用)
 */
@RestController
@RequestMapping("/open")
@RequiredArgsConstructor
public class OpenContentController {

    private final SecSectionMapper sectionMapper;
    private final SecContentService contentService;

    /**
     * 公开板块列表（GET /open/section/list，免登录）<br>
     * 只取启用板块并按 sort 升序，供展示前台导航。
     */
    @GetMapping("/section/list")
    public R<List<SecSection>> sectionList() {
        return R.ok(sectionMapper.selectList(new LambdaQueryWrapper<SecSection>()
                .eq(SecSection::getStatus, 1)
                .orderByAsc(SecSection::getSort)));
    }

    /**
     * 公开内容分页（GET /open/content/page，免登录）<br>
     * 参数 sectionCode：板块编码，可选；只返回已发布内容。
     */
    @GetMapping("/content/page")
    public R<PageResult<ContentVO>> contentPage(@RequestParam(required = false) String sectionCode,
                                                @RequestParam(defaultValue = "1") long current,
                                                @RequestParam(defaultValue = "10") long size) {
        Page<ContentVO> page = contentService.publicPageQuery(sectionCode, current, size);
        return R.ok(PageResult.of(page));
    }

    /**
     * 公开内容详情（GET /open/content/{id}，免登录）<br>
     * 仅已发布内容可访问，并累加浏览量。
     */
    @GetMapping("/content/{id}")
    public R<ContentDetailVO> contentDetail(@PathVariable Long id) {
        return R.ok(contentService.publicDetail(id));
    }
}
