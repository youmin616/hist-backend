package com.nhyz.xsg.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nhyz.xsg.common.api.PageResult;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.entity.po.SysOperationLog;
import com.nhyz.xsg.entity.vo.LogIntegrityVO;
import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.service.entity.SysOperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志查询与完整性校验
 */
@RestController
@RequestMapping("/system/log")
@RequiredArgsConstructor
public class LogController {

    private final SysOperationLogService operationLogService;

    /**
     * 分页查询操作日志（GET /system/log/page，仅ADMIN）<br>
     * 参数：current/size 分页；username 操作人、module 所属模块可选过滤。
     */
    @GetMapping("/page")
    public R<PageResult<SysOperationLog>> page(@RequestParam(defaultValue = "1") long current,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String username,
                                               @RequestParam(required = false) String module) {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可查看操作日志");
        }
        Page<SysOperationLog> page = operationLogService.pageQuery(current, size, username, module);
        return R.ok(PageResult.of(page));
    }

    /** 校验全部日志哈希链，仅ADMIN；历史空哈希单独计数，不判为篡改。 */
    @GetMapping("/verify")
    public R<LogIntegrityVO> verify() {
        if (!com.nhyz.xsg.security.SecurityUtil.hasRole("ADMIN")) {
            throw new BizException(403, "仅超级管理员可校验操作日志");
        }
        return R.ok(operationLogService.verifyChain());
    }
}
