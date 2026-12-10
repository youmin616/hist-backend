package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.VisitSaveDTO;
import com.nhyz.xsg.entity.po.PortalPage;
import com.nhyz.xsg.entity.vo.LibMaterialVO;
import com.nhyz.xsg.entity.vo.PortalOverviewVO;
import com.nhyz.xsg.service.business.PortalSettingService;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** 门户公开接口(无需登录, /open/**) */
@RestController
@RequestMapping("/open")
@RequiredArgsConstructor
public class OpenPortalController {

    private final PortalSettingService settingService;
    private final com.nhyz.xsg.service.business.PortalPageService portalPageService;
    private final com.nhyz.xsg.service.entity.LibMaterialService materialService;

    /**
     * 门户公开配置（GET /open/portal/config，免登录）<br>
     * 返回馆名、简介等可公开的门户设置键值对，供展示前台初始化。
     */
    @GetMapping("/portal/config")
    public R<Map<String, String>> config() {
        return R.ok(settingService.publicConfig());
    }

    /**
     * 门户总览（GET /open/portal/overview，免登录）<br>
     * 返回门户首页所需的轮播、板块概览等聚合数据。
     */
    @GetMapping("/portal/overview")
    public R<PortalOverviewVO> overview() {
        return R.ok(settingService.overview());
    }

    /**
     * 公开资料分页（GET /open/material/page，免登录）<br>
     * 参数：current/size 分页；category 资料分类、title 标题模糊可选过滤。
     */
    @GetMapping("/material/page")
    public R<PageResult<LibMaterialVO>> materialPage(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String title) {
        Page<LibMaterialVO> page =
                settingService.publicMaterialPage(current, size, category, title);
        return R.ok(PageResult.of(page));
    }

    /**
     * 公开资料详情（GET /open/material/{id}，免登录）<br>
     * 仅启用资料可访问，完整返回描述、案例字段与媒体地址，不公开内部状态。
     */
    @GetMapping("/material/{id}")
    public R<LibMaterialVO> materialDetail(@PathVariable Long id) {
        LibMaterialVO detail = materialService.detail(id);
        if (!"ENABLED".equals(detail.getStatus())) {
            throw new com.nhyz.xsg.exception.BizException("资料不存在或未启用");
        }
        detail.setStatus(null);
        return R.ok(detail);
    }

    /**
     * 全站搜索（GET /open/search?keyword，免登录）<br>
     * 同时检索已发布内容（标题/正文）与资料库（标题/描述），各返回最多 20 条。
     */
    @GetMapping("/search")
    public R<Map<String, Object>> search(@RequestParam String keyword) {
        return R.ok(settingService.searchAll(keyword));
    }

    /**
     * 门户访问埋点（POST /open/visit，免登录）<br>
     * 参数 dto：访问页面 page、板块编码 sectionCode；结合客户端 IP 与 UA 记录访问日志供统计。
     */
    /**
     * 已发布可视化页面（GET /open/page/{id}，免登录）<br>
     * 供展厅渲染拖拽编辑器生成的页面。
     */
    @GetMapping("/page/{id}")
    public R<PortalPage> publishedPage(@PathVariable Long id) {
        return R.ok(portalPageService.publishedPage(id));
    }

    @PostMapping("/visit")
    public R<Void> visit(@RequestBody VisitSaveDTO dto, HttpServletRequest request) {
        settingService.recordVisit(
                dto.getPage(),
                dto.getSectionCode(),
                getClientIp(request),
                request.getHeader("User-Agent"));
        return R.ok();
    }

    /** 解析客户端真实 IP：优先取代理头 X-Forwarded-For / X-Real-IP，兜底用 remoteAddr */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isBlank()) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}
