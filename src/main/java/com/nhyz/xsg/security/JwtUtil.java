package com.nhyz.xsg.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类: 负责 token 的生成、解析与校验, 基于 HMAC-SHA 对称密钥签名。
 * 密钥与有效期通过配置项 xsg.jwt.secret / xsg.jwt.expire-hours 注入。
 */
@Component
public class JwtUtil {

    /** 签名密钥原文（配置项 xsg.jwt.secret） */
    @Value("${xsg.jwt.secret}")
    private String secret;

    /** token 有效期（小时, 配置项 xsg.jwt.expire-hours） */
    @Getter
    @Value("${xsg.jwt.expire-hours}")
    private long expireHours;

    /** 由 secret 派生的 HMAC-SHA 密钥, 启动时初始化一次后复用 */
    private SecretKey key;

    /** 启动时将 secret 转换为 jjwt 要求的 SecretKey, 避免每次签名重复构造 */
    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 token, subject = username, claim 附带 userId
     */
    public String generateToken(Long userId, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        Date now = new Date();
        Date expireAt = new Date(now.getTime() + expireHours * 3600_000L);
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expireAt)
                .signWith(key)
                .compact();
    }

    /**
     * 解析 token, 校验失败抛异常
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 校验 token 是否有效: 签名正确且未过期返回 true, 解析抛出的任何异常都视为无效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /** 从 token 中取用户名（subject）, 解析失败抛异常 */
    public String getUsername(String token) {
        return parseToken(token).getSubject();
    }

    /** 从 token 的 userId claim 中取用户 ID, 兼容数字/字符串两种反序列化形式 */
    public Long getUserId(String token) {
        Object userId = parseToken(token).get("userId");
        if (userId instanceof Number number) {
            return number.longValue();
        }
        return userId == null ? null : Long.valueOf(userId.toString());
    }
}
