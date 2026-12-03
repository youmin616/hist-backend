package com.nhyz.xsg.controller;

import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.PortalPage;
import com.nhyz.xsg.service.business.PortalPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 可视化编辑页面接口（拖拽编辑器）
 */
@RestController
@RequestMapping("/portal/page")
@RequiredArgsConstructor
public class PortalPageController {

    private final PortalPageService portalPageService;

    /**
     * 页面列表（GET /portal/page/list，需登录）
     */
    @GetMapping("/list")
    public R<List<PortalPage>> list() {
        return R.ok(portalPageService.listPages());
    }

    /**
     * 页面详情含区块 JSON（GET /portal/page/{id}，需登录）
     */
    @GetMapping("/{id}")
    public R<PortalPage> detail(@PathVariable Long id) {
        return R.ok(portalPageService.getById(id));
    }

    /**
     * 新建/保存页面（POST /portal/page，需登录）
     */
    @PostMapping
    @OpLog(value = "保存可视化页面", module = "内容管理")
    public R<Void> save(@RequestBody PortalPage page) {
        portalPageService.savePage(page);
        return R.ok();
    }

    /**
     * 修改页面（PUT /portal/page/{id}，需登录）
     */
    @PutMapping("/{id}")
    @OpLog(value = "修改可视化页面", module = "内容管理")
    public R<Void> update(@PathVariable Long id, @RequestBody PortalPage page) {
        page.setId(id);
        portalPageService.savePage(page);
        return R.ok();
    }

    /**
     * 发布/下架（PUT /portal/page/{id}/status {status:PUBLISHED/OFFLINE}）
     */
    @PutMapping("/{id}/status")
    @OpLog(value = "可视化页面发布状态变更", module = "内容管理")
    public R<Void> changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        portalPageService.changeStatus(id, body.get("status"));
        return R.ok();
    }

    /**
     * 删除页面（DELETE /portal/page/{id}，需登录）
     */
    @DeleteMapping("/{id}")
    @OpLog(value = "删除可视化页面", module = "内容管理")
    public R<Void> delete(@PathVariable Long id) {
        portalPageService.removeById(id);
        return R.ok();
    }
}
