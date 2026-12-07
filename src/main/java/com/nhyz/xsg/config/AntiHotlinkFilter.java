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
 *
 * <p>空 Referer（直接打开/下载）放行；有 Referer 时仅允许同站点及白名单来源， 防止他站直接盗链我校史图片与附件。白名单可通过 xsg.allowed-referers 配置。
 */
@Component
public class AntiHotlinkFilter extends HttpFilter {

    /** 允许的 Referer 前缀（逗号分隔），为空表示仅同站点 */
    @Value("${xsg.allowed-referers:}")
    private String allowedReferers;

    @Override
    protected void doFilter(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String uri = request.getRequestURI();
        // 实际 URI 含 context-path(/api)，按 contextPath + /files/ 判断，避免匹配失效
        if (uri.startsWith(request.getContextPath() + "/files/")) {
            String referer = request.getHeader("Referer");
            org.slf4j.LoggerFactory.getLogger(AntiHotlinkFilter.class)
                    .info("防盗链检查: uri={}, referer={}", uri, referer);
            if (referer != null && !referer.isBlank() && !isAllowed(referer, request)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter()
                        .write("{\"code\":403,\"msg\":\"防盗链拦截：禁止外部站点引用本馆资源\",\"data\":null}");
                return;
            }
        }
        chain.doFilter(request, response);
    }

    /** 按协议、主机和端口判断来源，防止“合法域名.attacker.com”等前缀绕过。 */
    private boolean isAllowed(String referer, HttpServletRequest request) {
        try {
            java.net.URI source = java.net.URI.create(referer);
            if (sameOrigin(
                    source,
                    request.getScheme(),
                    request.getServerName(),
                    request.getServerPort())) {
                return true;
            }
            if (allowedReferers != null && !allowedReferers.isBlank()) {
                for (String item : allowedReferers.split(",")) {
                    if (item.isBlank()) {
                        continue;
                    }
                    java.net.URI allowed = java.net.URI.create(item.trim());
                    if (sameOrigin(
                            source, allowed.getScheme(), allowed.getHost(), allowed.getPort())) {
                        return true;
                    }
                }
            }
            return false;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private boolean sameOrigin(java.net.URI source, String scheme, String host, int port) {
        if (source.getScheme() == null || source.getHost() == null || host == null) {
            return false;
        }
        int expectedPort = port >= 0 ? port : ("https".equalsIgnoreCase(scheme) ? 443 : 80);
        int sourcePort =
                source.getPort() >= 0
                        ? source.getPort()
                        : ("https".equalsIgnoreCase(source.getScheme()) ? 443 : 80);
        return source.getScheme().equalsIgnoreCase(scheme)
                && source.getHost().equalsIgnoreCase(host)
                && sourcePort == expectedPort;
    }
}
