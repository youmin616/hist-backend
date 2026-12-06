package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.MaterialAuditDTO;
import com.nhyz.xsg.entity.po.AiMaterial;
import com.nhyz.xsg.service.entity.AiMaterialService;
import com.nhyz.xsg.entity.vo.AiMaterialVO;
import com.nhyz.xsg.entity.vo.PmProjectMemberVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * AI 素材池(FULL_EDITOR/ADMIN)
 */
@RestController
@RequestMapping("/ai/material")
@RequiredArgsConstructor
public class AiMaterialController extends AiBaseController {

    private final AiMaterialService materialService;

    /**
     * 分页查询 AI 素材（GET /ai/material/page，需登录且角色 FULL_EDITOR/ADMIN）<br>
     * 参数：current/size 分页；sectionCode 板块、status 审核状态、title 标题模糊可选过滤。
     */
    @GetMapping("/page")
    public R<PageResult<AiMaterialVO>> page(@RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String sectionCode,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String title) {
        requireMaterialRole();
        Page<AiMaterialVO> page = materialService.pageQuery(current, size, sectionCode, status, title);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询 AI 素材详情（GET /ai/material/{id}，需登录且角色 FULL_EDITOR/ADMIN）
     */
    @GetMapping("/{id}")
    public R<AiMaterial> detail(@PathVariable Long id) {
        requireMaterialRole();
        return R.ok(materialService.detail(id));
    }

    /**
     * AI 素材审核（PUT /ai/material/{id}/audit，需登录且角色 FULL_EDITOR/ADMIN）<br>
     * 参数 dto：审核结论（采用/弃用）与意见。
     */
    @PutMapping("/{id}/audit")
    @OpLog(value = "AI素材审核", module = "AI探查")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody MaterialAuditDTO dto) {
        requireMaterialRole();
        materialService.audit(id, dto);
        return R.ok();
    }

    /**
     * AI 素材转板块内容（POST /ai/material/{id}/to-content，需登录且角色 FULL_EDITOR/ADMIN）<br>
     * 将已采用的素材一键生成板块内容草稿，返回新内容 id。
     */
    @PostMapping("/{id}/to-content")
    @OpLog(value = "AI素材转板块内容", module = "AI探查")
    public R<Long> toContent(@PathVariable Long id) {
        requireMaterialRole();
        return R.ok(materialService.toContent(id));
    }

    /**
     * 默认可改派成员（GET /ai/material/assignees，仅 ADMIN/FULL_EDITOR）。
     */
    @GetMapping("/assignees")
    public R<List<PmProjectMemberVO>> assignees() {
        requireMaterialRole();
        return R.ok(materialService.assigneeOptions());
    }

    /**
     * 改派素材负责人（PUT /ai/material/{id}/assign，仅 ADMIN/FULL_EDITOR）。
     */
    @PutMapping("/{id}/assign")
    @OpLog(value = "改派AI素材负责人", module = "AI探查")
    public R<Void> assign(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        requireMaterialRole();
        materialService.assign(id, body.get("assigneeId"));
        return R.ok();
    }
}
