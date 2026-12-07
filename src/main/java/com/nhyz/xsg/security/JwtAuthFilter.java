package com.nhyz.xsg.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器: 每个请求执行一次（OncePerRequestFilter）, 从 "Authorization: Bearer <token>" 请求头中解析并校验 token,
 * 通过后把 LoginUser 写入 SecurityContext, 供后续鉴权与业务代码取用。 未携带 token 或校验失败的请求不拦截, 按匿名继续, 由 Security 授权配置兜底。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    /** 认证请求头名 */
    private static final String HEADER = "Authorization";
    /** token 前缀（Bearer 规范, 注意末尾空格） */
    private static final String PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader(HEADER);
        // 仅处理携带 "Bearer <token>" 认证头的请求, 其余请求直接放行按匿名处理
        if (StringUtils.hasText(header) && header.startsWith(PREFIX)) {
            String token = header.substring(PREFIX.length());
            try {
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsername(token);
                    // 每次请求从数据库重新加载用户, 保证账号停用/角色变更立即生效
                    LoginUser loginUser =
                            (LoginUser) userDetailsService.loadUserByUsername(username);
                    if (loginUser.isEnabled()) {
                        // 构造已认证的 Authentication 并写入 SecurityContext
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        loginUser, null, loginUser.getAuthorities());
                        authentication.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                // token 解析/用户加载异常不阻断请求, 清空上下文按匿名继续, 由授权配置返回 401/403
                log.debug("JWT 解析失败: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}
