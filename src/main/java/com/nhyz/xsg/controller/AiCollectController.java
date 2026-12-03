package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.CollectTriggerDTO;
import com.nhyz.xsg.entity.po.AiCollectLog;
import com.nhyz.xsg.entity.vo.AiCollectLogVO;
import com.nhyz.xsg.entity.vo.CollectResultVO;
import com.nhyz.xsg.service.business.AiCollectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 采集触发与运行日志(仅 ADMIN)
 */
@RestController
@RequestMapping("/ai/collect")
@RequiredArgsConstructor
public class AiCollectController extends AiBaseController {

    private final AiCollectService collectService;

    /**
     * 手动触发 AI 采集（POST /ai/collect/trigger，需登录且仅 ADMIN）<br>
     * 参数 dto.sectionCode：目标板块编码；按该板块词库与来源执行一轮探查采集，返回采集结果。
     */
    @PostMapping("/trigger")
    @OpLog(value = "手动触发AI采集", module = "AI探查")
    public R<CollectResultVO> trigger(@Valid @RequestBody CollectTriggerDTO dto) {
        requireAdmin();
        return R.ok(collectService.collect(dto.getSectionCode(), AiCollectLog.TRIGGER_MANUAL));
    }

    /**
     * 采集运行日志分页（GET /ai/collect/logs，需登录且仅 ADMIN）<br>
     * 参数 current/size：分页；每条含触发方式、板块、四项计数、耗时与来源成败摘要。
     */
    @GetMapping("/logs")
    public R<PageResult<AiCollectLogVO>> logs(@RequestParam(defaultValue = "1") long current,
                                              @RequestParam(defaultValue = "10") long size) {
        requireAdmin();
        Page<AiCollectLogVO> page = collectService.logPage(current, size);
        return R.ok(PageResult.of(page));
    }
}
