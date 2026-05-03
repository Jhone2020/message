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
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expire))
                .signWith(key)
                .compact();
    }

    /**
     * 解析token，获取用户ID
     */
    public Long getUserIdFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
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

    /**
     * 验证Token是否有效（不被篡改且未过期）
     */
    public Boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);
            Date expiration = claims.getExpiration();
            boolean isExpired = expiration.before(new Date());
            return !isExpired;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 解析token，获取所有claims（私有方法）
     */
    private Claims parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}