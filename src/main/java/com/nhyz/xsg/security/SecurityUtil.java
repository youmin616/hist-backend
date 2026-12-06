package com.nhyz.xsg.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * 获取当前登录用户信息的工具类: 以静态方法从 SecurityContext 中读取
 * （由 JwtAuthFilter 在请求进入时写入）, 未登录时返回 null 或空集合。
 */
public class SecurityUtil {

    private SecurityUtil() {
    }

    /** 当前登录用户, 未登录返回 null */
    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            return loginUser;
        }
        return null;
    }

    /** 当前用户 ID, 未登录返回 null */
    public static Long getUserId() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUserId();
    }

    /** 当前用户名, 未登录返回 null */
    public static String getUsername() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null ? null : loginUser.getUsername();
    }

    /** 当前用户角色编码列表, 未登录返回空集合 */
    public static List<String> getRoles() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null || loginUser.getRoles() == null
                ? Collections.emptyList() : loginUser.getRoles();
    }

    /** 当前用户是否拥有指定角色编码 */
    public static boolean hasRole(String roleCode) {
        return getRoles().contains(roleCode);
    }

    /** 当前用户授权板块编码列表(EDITOR 用; 空列表表示不限制), 未登录返回空集合 */
    public static List<String> getSections() {
        LoginUser loginUser = getLoginUser();
        return loginUser == null || loginUser.getSections() == null
                ? Collections.emptyList() : loginUser.getSections();
    }

    /** 板块访问校验：管理员/全板块编辑员不限，单板块编辑员必须有明确授权。 */
    public static boolean hasSection(String sectionCode) {
        if (hasRole("ADMIN") || hasRole("FULL_EDITOR")) {
            return true;
        }
        return hasRole("SECTION_EDITOR") && StringUtils.hasText(sectionCode)
                && getSections().contains(sectionCode);
    }

    /**
     * 板块内容编辑权限: ADMIN/FULL_EDITOR 全部板块; SECTION_EDITOR 按授权板块; LIB_EDITOR 仅资料库。
     */
    public static boolean canEditContent(String sectionCode) {
        if (hasRole("ADMIN") || hasRole("FULL_EDITOR")) {
            return true;
        }
        // 只有板块编辑角色可以写内容；审核员、资料库编辑员和只读用户均不能借此越权。
        if (!hasRole("SECTION_EDITOR")) {
            return false;
        }
        return StringUtils.hasText(sectionCode) && getSections().contains(sectionCode);
    }

    /**
     * 资料库编辑权限: ADMIN/FULL_EDITOR/LIB_EDITOR 可编辑; 其他角色只读
     */
    public static boolean canEditLibrary() {
        return hasRole("ADMIN") || hasRole("FULL_EDITOR") || hasRole("LIB_EDITOR");
    }

    /**
     * 外部审核权限（征集活动/投稿审核）: ADMIN/AUDITOR/EXTERNAL_AUDITOR
     */
    public static boolean canAuditExternal() {
        return hasRole("ADMIN") || hasRole("EXTERNAL_AUDITOR");
    }

    /**
     * 内部审核权限（板块内容三级审核）: ADMIN/AUDITOR/INTERNAL_AUDITOR
     */
    public static boolean canAuditInternal() {
        return hasRole("ADMIN") || hasRole("INTERNAL_AUDITOR");
    }

    /**
     * 用户管理写权限: 仅 ADMIN 可全量管理; INTERNAL_AUDITOR/FULL_EDITOR 可有限选派角色
     */
    public static boolean canManageUsers() {
        return hasRole("ADMIN") || hasRole("INTERNAL_AUDITOR") || hasRole("FULL_EDITOR");
    }
}
