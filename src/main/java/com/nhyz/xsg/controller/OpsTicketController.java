package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.annotation.OpLog;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.dto.OpsTicketActionDTO;
import com.nhyz.xsg.entity.po.OpsTicket;
import com.nhyz.xsg.entity.po.OpsTicketEvent;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.security.SecurityUtil;
import com.nhyz.xsg.service.business.OpsTicketService;
import com.nhyz.xsg.service.entity.OpsTicketEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 运维工单管理：仅超级管理员可查询和操作。 */
@RestController
@RequestMapping("/system/ticket")
@RequiredArgsConstructor
public class OpsTicketController {

    private final OpsTicketService ticketService;
    private final OpsTicketEventService eventService;

    @GetMapping("/page")
    public R<PageResult<OpsTicket>> page(@RequestParam(defaultValue = "1") long current,
                                         @RequestParam(defaultValue = "10") long size,
                                         @RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String ticketType,
                                         @RequestParam(required = false) Integer ticketLevel,
                                         @RequestParam(required = false) String status) {
        requireAdmin();
        Page<OpsTicket> page = ticketService.pageQuery(current, size, keyword, ticketType, ticketLevel, status);
        return R.ok(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public R<OpsTicket> detail(@PathVariable Long id) {
        requireAdmin();
        return R.ok(ticketService.getDetail(id));
    }

    @GetMapping("/{id}/events")
    public R<List<OpsTicketEvent>> events(@PathVariable Long id) {
        requireAdmin();
        ticketService.getDetail(id);
        return R.ok(eventService.listByTicket(id));
    }

    @PostMapping
    @OpLog(value = "登记运维工单", module = "运维工单")
    public R<OpsTicket> create(@RequestBody OpsTicket ticket) {
        requireAdmin();
        return R.ok(ticketService.createTicket(ticket));
    }

    @PostMapping("/{id}/response")
    @OpLog(value = "响应运维工单", module = "运维工单")
    public R<Void> respond(@PathVariable Long id, @RequestBody OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.respond(id, action);
        return R.ok();
    }

    @PostMapping("/{id}/progress")
    @OpLog(value = "登记工单处理进度", module = "运维工单")
    public R<Void> progress(@PathVariable Long id, @RequestBody OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.progress(id, action);
        return R.ok();
    }

    @PostMapping("/{id}/solution")
    @OpLog(value = "登记工单解决方案", module = "运维工单")
    public R<Void> solution(@PathVariable Long id, @RequestBody OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.solution(id, action);
        return R.ok();
    }

    @PostMapping("/{id}/resolve")
    @OpLog(value = "提交工单解决结果", module = "运维工单")
    public R<Void> resolve(@PathVariable Long id, @RequestBody OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.resolve(id, action);
        return R.ok();
    }

    @PostMapping("/{id}/confirm")
    @OpLog(value = "确认运维工单完成", module = "运维工单")
    public R<Void> confirm(@PathVariable Long id, @RequestBody(required = false) OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.confirm(id, action);
        return R.ok();
    }

    @PostMapping("/{id}/archive")
    @OpLog(value = "归档运维工单", module = "运维工单")
    public R<Void> archive(@PathVariable Long id, @RequestBody(required = false) OpsTicketActionDTO action) {
        requireAdmin();
        ticketService.archive(id, action);
        return R.ok();
    }

    private void requireAdmin() {
        if (!SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可管理运维工单");
        }
    }
}
