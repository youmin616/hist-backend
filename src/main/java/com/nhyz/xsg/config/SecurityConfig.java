package com.nhyz.xsg.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhyz.xsg.common.api.R;
import com.nhyz.xsg.security.JwtAuthFilter;

import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;

/** Spring Security 配置: JWT 无状态认证, 除放行清单外接口默认要求登录 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper objectMapper;

    /** 密码加密器: 使用 BCrypt, 用于账号密码的加密存储与登录校验 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** 核心安全过滤链: CSRF/会话策略/放行清单/异常 JSON 返回/JWT 过滤器挂载 */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 前后端分离 + JWT 认证, 不依赖 Cookie/Session, 天然不受 CSRF 攻击, 故禁用
                .csrf(csrf -> csrf.disable())
                // 无状态会话: 不创建 HttpSession, 每次请求由 JWT 过滤器解析 Token 还原身份
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth ->
                                auth
                                        // 放行清单: 登录接口、上传文件访问、门户开放接口(/open/**)、Spring 错误页
                                        .requestMatchers(
                                                "/auth/login", "/files/**", "/open/**", "/error")
                                        .permitAll()
                                        // 其余接口一律要求已认证
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(
                        handling ->
                                handling
                                        // 未登录/Token 失效访问受保护接口时返回 401 JSON
                                        .authenticationEntryPoint(
                                                (request, response, authException) ->
                                                        writeJson(response, 401, "未登录或登录已过期"))
                                        // 已登录但权限不足时返回 403 JSON
                                        .accessDeniedHandler(
                                                (request, response, accessDeniedException) ->
                                                        writeJson(response, 403, "没有权限访问该资源")))
                // JWT 过滤器置于用户名密码认证过滤器之前, 先解析 Token 写入 SecurityContext
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /** 以统一返回体 R 的 JSON 格式写出错误响应, 便于前端按统一结构处理 */
    private void writeJson(HttpServletResponse response, int code, String msg)
            throws java.io.IOException {
        response.setStatus(code);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, msg)));
    }
}
