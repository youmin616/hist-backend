package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PmRequirement;
import com.nhyz.xsg.service.entity.PmRequirementService;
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

/**
 * 意向需求存档接口
 */
@RestController
@RequestMapping("/pm/requirement")
@RequiredArgsConstructor
public class PmRequirementController {

    private final PmRequirementService requirementService;

    /**
     * 意向需求分页（GET /pm/requirement/page，需登录）<br>
     * 参数 projectId/status 可空，按创建时间倒序。
     */
    @GetMapping("/page")
    public R<PageResult<PmRequirement>> page(@RequestParam(defaultValue = "1") long current,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) Long projectId,
                                             @RequestParam(required = false) String status) {
        Page<PmRequirement> page = requirementService.pageQuery(current, size, projectId, status);
        return R.ok(PageResult.of(page));
    }

    /**
     * 新增意向需求（POST /pm/requirement，需登录）<br>
     * 默认 NEW 待评估状态。
     */
    @PostMapping
    @OpLog(value = "新增意向需求", module = "需求管理")
    public R<Void> create(@RequestBody PmRequirement requirement) {
        requirementService.createRequirement(requirement);
        return R.ok();
    }

    /**
     * 修改意向需求（PUT /pm/requirement，需登录）<br>
     * 必含 id，可更新内容/亮点/状态。
     */
    @PutMapping
    @OpLog(value = "修改意向需求", module = "需求管理")
    public R<Void> update(@RequestBody PmRequirement requirement) {
        requirementService.updateRequirement(requirement);
        return R.ok();
    }

    /**
     * 删除意向需求（DELETE /pm/requirement/{id}，需登录，逻辑删除）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除意向需求", module = "需求管理")
    public R<Void> delete(@PathVariable Long id) {
        requirementService.deleteRequirement(id);
        return R.ok();
    }
}
