package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.AiKeyword;
import com.nhyz.xsg.service.entity.AiKeywordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * AI 探查词库(仅 ADMIN)
 */
@RestController
@RequestMapping("/ai/keyword")
@RequiredArgsConstructor
public class AiKeywordController extends AiBaseController {

    private final AiKeywordService keywordService;

    /**
     * 查询探查关键词列表（GET /ai/keyword/list，需登录）<br>
     * 参数 sectionCode：板块编码，可选过滤。
     */
    @GetMapping("/list")
    public R<List<AiKeyword>> list(@RequestParam(required = false) String sectionCode) {
        requireAdmin();
        return R.ok(keywordService.listBySection(sectionCode));
    }

    /**
     * 新增探查关键词（POST /ai/keyword，需登录且仅 ADMIN）<br>
     * 参数 keyword：关键词、所属板块等，AI 采集时按词库检索。
     */
    @PostMapping
    @OpLog(value = "新增探查关键词", module = "AI探查")
    public R<Void> create(@RequestBody AiKeyword keyword) {
        requireAdmin();
        keywordService.createKeyword(keyword);
        return R.ok();
    }

    /**
     * 修改探查关键词（PUT /ai/keyword/{id}，需登录且仅 ADMIN）
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改探查关键词", module = "AI探查")
    public R<Void> update(@PathVariable Long id, @RequestBody AiKeyword keyword) {
        requireAdmin();
        keywordService.updateKeyword(id, keyword);
        return R.ok();
    }

    /**
     * 删除探查关键词（DELETE /ai/keyword/{id}，需登录且仅 ADMIN）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除探查关键词", module = "AI探查")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        keywordService.deleteKeyword(id);
        return R.ok();
    }
}
