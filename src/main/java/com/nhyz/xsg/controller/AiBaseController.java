package com.nhyz.xsg.controller;

import com.nhyz.xsg.exception.BizException;
import com.nhyz.xsg.security.SecurityUtil;

import java.util.Arrays;

/**
 * AI 模块角色校验基类
 */
abstract class AiBaseController {

    /** 词库、来源、探查触发和运行日志：超级管理员与全板块编辑员均可使用。 */
    protected void requireAdmin() {
        requireRoles("ADMIN", "FULL_EDITOR");
    }

    /** 素材池：超级管理员与全板块编辑员。 */
    protected void requireMaterialRole() {
        requireRoles("FULL_EDITOR", "ADMIN");
    }

    /** 文本辅助生成允许实际内容编辑者使用，不只限全板块编辑员。 */
    protected void requireTextRole() {
        requireRoles("ADMIN", "FULL_EDITOR", "LIB_EDITOR", "SECTION_EDITOR");
    }

    /** 任一角色命中即放行，否则抛 403 */
    private void requireRoles(String... roles) {
        boolean ok = Arrays.stream(roles).anyMatch(SecurityUtil::hasRole);
        if (!ok) {
            throw new BizException(403, "没有权限执行该操作, 需要角色: " + String.join("/", roles));
        }
    }
}
