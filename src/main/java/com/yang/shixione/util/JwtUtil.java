package com.yang.shixione.util;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类（适配Spring Boot 3.x + Java 17）
 */
@Component
public class JwtUtil {

    // 密钥（至少32位，自定义，建议放在配置文件）
    @Value("${jwt.secret:yang1234567890yang1234567890yang123}")
    private String secret;

    // token过期时间（2小时）
    @Value("${jwt.expire:7200000}")
    private Long expire;

    /**
     * 生成token（存入用户ID）
     */
    public String generateToken(Long userId) {
        // 1. 生成密钥
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        // 2. 设置token的载荷（自定义数据）
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        // 3. 生成token
        return Jwts.builder()
                .claims(claims) // 载荷
                .issuedAt(new Date()) // 签发时间
                .expiration(new Date(System.currentTimeMillis() + expire)) // 过期时间
                .signWith(key) // 签名
                .compact();
    }

    /**
     * 解析token，获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
            // 解析token
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            // 获取用户ID
            return claims.get("userId", Long.class);
        } catch (Exception e) {
            throw new RuntimeException("token解析失败：" + e.getMessage());
        }
    }

    /**
     * 校验token是否过期
     */
    public boolean isTokenExpired(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getExpiration().before(new Date());
    }
}