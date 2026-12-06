package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.BatchDTO;
import com.nhyz.xsg.entity.dto.ContentAuditDTO;
import com.nhyz.xsg.entity.dto.ContentSaveDTO;
import com.nhyz.xsg.entity.dto.ContentUpdateDTO;
import com.nhyz.xsg.entity.dto.RestoreDTO;
import com.nhyz.xsg.entity.dto.TopDTO;
import com.nhyz.xsg.entity.po.SecContentVersion;
import com.nhyz.xsg.service.business.SecContentService;
import com.nhyz.xsg.entity.vo.ContentDetailVO;
import com.nhyz.xsg.entity.vo.ContentVO;
import com.nhyz.xsg.entity.vo.ContentVersionVO;
import jakarta.validation.Valid;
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
 * 板块内容管理(三级审核 + 版本回溯)
 */
@RestController
@RequestMapping("/sec/content")
@RequiredArgsConstructor
public class SecContentController {

    private final SecContentService contentService;

    /**
     * 分页查询内容列表（GET /sec/content/page，需登录）<br>
     * 参数：current/size 分页；sectionId 板块；status 审核状态；contentType 内容类型；title 标题模糊。
     */
    @GetMapping("/page")
    public R<PageResult<ContentVO>> page(@RequestParam(defaultValue = "1") long current,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) Long sectionId,
                                         @RequestParam(required = false) String status,
                                         @RequestParam(required = false) String contentType,
                                         @RequestParam(required = false) String title) {
        Page<ContentVO> page = contentService.pageQuery(current, size, sectionId, status, contentType, title);
        return R.ok(PageResult.of(page));
    }

    /**
     * 查询内容详情（GET /sec/content/{id}，需登录）<br>
     * 含正文、附件及审核记录等完整信息。
     */
    @GetMapping("/{id}")
    public R<ContentDetailVO> detail(@PathVariable Long id) {
        return R.ok(contentService.detail(id));
    }

    /**
     * 新增内容（POST /sec/content，需登录）<br>
     * 保存为草稿，需走"提交审核"后进入三级审核流。
     */
    @PostMapping
    @OpLog(value = "新增内容", module = "内容管理")
    public R<Void> create(@Valid @RequestBody ContentSaveDTO dto) {
        contentService.createContent(dto);
        return R.ok();
    }

    /**
     * 修改内容（PUT /sec/content，需登录）<br>
     * 参数 dto：必含 id；修改会留存版本快照，支持版本回溯。
     */
    @PutMapping
    @OpLog(value = "修改内容", module = "内容管理")
    public R<Void> update(@Valid @RequestBody ContentUpdateDTO dto) {
        contentService.updateContent(dto);
        return R.ok();
    }

    /**
     * 提交审核（PUT /sec/content/{id}/submit，需登录）<br>
     * 草稿/驳回状态的内容提交后进入待审核状态。
     */
    @PutMapping("/{id}/submit")
    @OpLog(value = "提交审核", module = "内容管理")
    public R<Void> submit(@PathVariable Long id) {
        contentService.submit(id);
        return R.ok();
    }

    /** 审核中撤回为草稿，编辑员可修改后重新提交。 */
    @PutMapping("/{id}/withdraw")
    @OpLog(value = "撤回内容审核", module = "内容管理")
    public R<Void> withdraw(@PathVariable Long id) {
        contentService.withdraw(id);
        return R.ok();
    }

    /**
     * 内容审核（PUT /sec/content/{id}/audit，需登录）<br>
     * 参数 dto：审核结论（通过/驳回）与意见；按三级审核流推进状态。
     */
    @PutMapping("/{id}/audit")
    @OpLog(value = "内容审核", module = "内容管理")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody ContentAuditDTO dto) {
        contentService.audit(id, dto);
        return R.ok();
    }

    /**
     * 设置/取消置顶（PUT /sec/content/{id}/top，需登录）<br>
     * 参数 dto.isTop：1 置顶、0 取消。
     */
    @PutMapping("/{id}/top")
    @OpLog(value = "设置置顶", module = "内容管理")
    public R<Void> top(@PathVariable Long id, @Valid @RequestBody TopDTO dto) {
        contentService.updateTop(id, dto.getIsTop());
        return R.ok();
    }

    /**
     * 下架内容（PUT /sec/content/{id}/offline，需登录）<br>
     * 已发布内容下架后门户不再展示。
     */
    @PutMapping("/{id}/offline")
    @OpLog(value = "下架内容", module = "内容管理")
    public R<Void> offline(@PathVariable Long id) {
        contentService.offline(id);
        return R.ok();
    }

    /**
     * 批量操作内容（PUT /sec/content/batch，需登录）<br>
     * 参数 dto：id 列表 + 操作类型（批量提交/下架/删除等）。
     */
    @PutMapping("/batch")
    @OpLog(value = "批量操作内容", module = "内容管理")
    public R<Void> batch(@Valid @RequestBody BatchDTO dto) {
        contentService.batch(dto);
        return R.ok();
    }

    /**
     * 删除内容（DELETE /sec/content/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除内容", module = "内容管理")
    public R<Void> delete(@PathVariable Long id) {
        contentService.deleteContent(id);
        return R.ok();
    }

    /**
     * 查询内容版本列表（GET /sec/content/{id}/versions，需登录）<br>
     * 返回历次修改留存的版本快照，供回溯对比。
     */
    @GetMapping("/{id}/versions")
    public R<List<ContentVersionVO>> versions(@PathVariable Long id) {
        return R.ok(contentService.versions(id));
    }

    /**
     * 查询版本快照详情（GET /sec/content/version/{versionId}，需登录）
     */
    @GetMapping("/version/{versionId}")
    public R<SecContentVersion> versionDetail(@PathVariable Long versionId) {
        return R.ok(contentService.versionDetail(versionId));
    }

    /**
     * 还原到历史版本（POST /sec/content/{id}/restore，需登录）<br>
     * 参数 dto.versionId：目标版本 id；以该版本快照覆盖当前内容。
     */
    @PostMapping("/{id}/restore")
    @OpLog(value = "还原内容版本", module = "内容管理")
    public R<Void> restore(@PathVariable Long id, @Valid @RequestBody RestoreDTO dto) {
        contentService.restore(id, dto.getVersionId());
        return R.ok();
    }
}
