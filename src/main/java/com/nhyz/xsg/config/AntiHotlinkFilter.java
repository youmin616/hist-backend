package com.nhyz.xsg.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 静态资源防盗链过滤器（/files/**）
 * <p>空 Referer（直接打开/下载）放行；有 Referer 时仅允许同站点及白名单来源，
 * 防止他站直接盗链我校史图片与附件。白名单可通过 xsg.allowed-referers 配置。</p>
 */
@Component
public class AntiHotlinkFilter extends HttpFilter {

    /** 允许的 Referer 前缀（逗号分隔），为空表示仅同站点 */
    @Value("${xsg.allowed-referers:}")
    private String allowedReferers;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws IOException, ServletException {
        String uri = request.getRequestURI();
        // 实际 URI 含 context-path(/api)，按 contextPath + /files/ 判断，避免匹配失效
        if (uri.startsWith(request.getContextPath() + "/files/")) {
            String referer = request.getHeader("Referer");
            org.slf4j.LoggerFactory.getLogger(AntiHotlinkFilter.class)
                    .info("防盗链检查: uri={}, referer={}", uri, referer);
            if (referer != null && !referer.isBlank() && !isAllowed(referer, request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":403,\"msg\":\"防盗链拦截：禁止外部站点引用本馆资源\",\"data\":null}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** 判断 Referer 是否合法：同站点或白名单前缀匹配 */
    private boolean isAllowed(String referer, HttpServletRequest request) {
        String host = request.getScheme() + "://" + request.getServerName();
        if (referer.startsWith(host)) {
            return true;
        }
        if (allowedReferers != null && !allowedReferers.isBlank()) {
            for (String allowed : allowedReferers.split(",")) {
                if (!allowed.isBlank() && referer.startsWith(allowed.trim())) {
                    return true;
                }
            }
        }
        return false;
    }
}
