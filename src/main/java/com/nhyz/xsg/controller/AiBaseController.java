package com.nhyz.xsg.controller;

import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.security.SecurityUtil;

import java.util.Arrays;

/**
 * AI 模块角色校验基类
 */
abstract class AiBaseController {

    /** 词库/来源/触发: 仅 ADMIN */
    protected void requireAdmin() {
        requireRoles("ADMIN");
    }

    /** 素材池: EDITOR/AUDITOR/ADMIN */
    protected void requireMaterialRole() {
        requireRoles("EDITOR", "AUDITOR", "ADMIN");
    }

    /** 任一角色命中即放行，否则抛 403 */
    private void requireRoles(String... roles) {
        boolean ok = Arrays.stream(roles).anyMatch(SecurityUtil::hasRole);
        if (!ok) {
            throw new BizException(403, "没有权限执行该操作, 需要角色: " + String.join("/", roles));
        }
    }
}
