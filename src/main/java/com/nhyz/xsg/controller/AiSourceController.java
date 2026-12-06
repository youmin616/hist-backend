package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.AiSource;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.entity.AiSourceService;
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
 * AI 探查来源管理(仅 ADMIN)
 */
@RestController
@RequestMapping("/ai/source")
@RequiredArgsConstructor
public class AiSourceController extends AiBaseController {

    private final AiSourceService sourceService;

    /**
     * 查询探查来源列表（GET /ai/source/list，需登录）<br>
     * 参数 sectionCode：板块编码，可选过滤；供采集配置与状态查看。
     */
    @GetMapping("/list")
    public R<List<AiSource>> list(@RequestParam(required = false) String sectionCode) {
        requireAdmin();
        return R.ok(sourceService.listBySection(sectionCode));
    }

    /**
     * 新增探查来源（POST /ai/source，需登录且仅 ADMIN）<br>
     * 参数 source：所属板块(支持 ALL 全部板块)、来源名称、抓取配置等；
     * sourceUrl 支持多行批量录入（每行一个网址），逐行各生成一条来源。
     */
    @PostMapping
    @OpLog(value = "新增探查来源", module = "AI探查")
    @org.springframework.transaction.annotation.Transactional
    public R<Integer> create(@RequestBody AiSource source) {
        requireAdmin();
        String url = source.getSourceUrl() == null ? "" : source.getSourceUrl().trim();
        // 仅按换行拆分，保留网址查询参数中合法的逗号。
        String[] urls = url.split("[\\r\\n]+");
        int created = 0;
        for (String u : urls) {
            String one = u.trim();
            if (one.isEmpty()) {
                continue;
            }
            AiSource item = new AiSource();
            item.setSectionCode(source.getSectionCode());
            item.setSourceName(source.getSourceName());
            item.setSourceUrl(one);
            item.setStatus(source.getStatus());
            sourceService.createSource(item);
            created++;
        }
        if (created == 0) {
            throw new BizException("来源URL不能为空");
        }
        return R.ok(created);
    }

    /**
     * 修改探查来源（PUT /ai/source/{id}，需登录且仅 ADMIN）
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改探查来源", module = "AI探查")
    public R<Void> update(@PathVariable Long id, @RequestBody AiSource source) {
        requireAdmin();
        sourceService.updateSource(id, source);
        return R.ok();
    }

    /**
     * 删除探查来源（DELETE /ai/source/{id}，需登录且仅 ADMIN）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除探查来源", module = "AI探查")
    public R<Void> delete(@PathVariable Long id) {
        requireAdmin();
        sourceService.deleteSource(id);
        return R.ok();
    }
}
