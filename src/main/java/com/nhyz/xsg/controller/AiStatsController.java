package com.nhyz.xsg.controller;

import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.service.entity.AiMaterialService;
import com.nhyz.xsg.entity.vo.AiStatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 采集统计
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiStatsController extends AiBaseController {

    private final AiMaterialService materialService;

    /**
     * AI 采集统计（GET /ai/stats，需登录且角色 EDITOR/AUDITOR/ADMIN）<br>
     * 返回素材总量、待审核数等汇总数据。
     */
    @GetMapping("/stats")
    public R<AiStatsVO> stats() {
        requireMaterialRole();
        return R.ok(materialService.stats());
    }
}
