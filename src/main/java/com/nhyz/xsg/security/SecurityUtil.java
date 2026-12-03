package com.nhyz.xsg.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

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

    /**
     * 板块级权限校验: ADMIN/AUDITOR 或授权列表为空(不限制)放行;
     * EDITOR 要求 sectionCode 在授权列表内; VIEWER 无写权限由上层角色校验拦截
     *
     * @param sectionCode 板块编码
     * @return 是否有该板块操作权限
     */
    public static boolean hasSection(String sectionCode) {
        if (hasRole("ADMIN") || hasRole("AUDITOR")) {
            return true;
        }
        List<String> sections = getSections();
        // 空列表 = 不限制
        return sections.isEmpty() || sections.contains(sectionCode);
    }
}
