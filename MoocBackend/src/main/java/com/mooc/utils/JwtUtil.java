package com.mooc.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

/**
 * JWT Token 工具类
 */
public class JwtUtil {
    
    /**
     * 密钥
     */
    private static final String PRIVATE_KEY = "mooc-system-jwt-secret-key-2024-for-secure-token-generation";
    
    /**
     * 获取签名密钥
     */
    private static SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(PRIVATE_KEY.getBytes());
    }
    
    /**
     * 有效期一周（毫秒）
     */
    private static final Integer EXPIRE_TIME = 1000 * 60 * 60 * 24 * 7;

    /**
     * 生成 JWT Token
     *
     * @param userId 用户ID
     * @param userRole 用户角色
     * @return JWT Token字符串
     */
    public static String generateToken(Integer userId, Integer userRole) {
        return Jwts.builder()
                .setHeaderParam("typ", "JWT")
                .setHeaderParam("alg", "HS384")
                .claim("userId", userId)
                .claim("userRole", userRole)
                .setSubject("用户认证")
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE_TIME))
                .setId(UUID.randomUUID().toString())
                .signWith(getSigningKey(), SignatureAlgorithm.HS384)
                .compact();
    }

    /**
     * 解析 JWT Token
     *
     * @param token JWT Token字符串
     * @return Claims对象，解析失败返回null
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从Token中获取用户ID
     *
     * @param token JWT Token字符串
     * @return 用户ID，解析失败返回null
     */
    public static Integer getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.get("userId", Integer.class);
        }
        return null;
    }

    /**
     * 从Token中获取用户角色
     *
     * @param token JWT Token字符串
     * @return 用户角色，解析失败返回null
     */
    public static Integer getUserRoleFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims != null) {
            return claims.get("userRole", Integer.class);
        }
        return null;
    }

    /**
     * 验证Token是否有效
     *
     * @param token JWT Token字符串
     * @return true表示有效，false表示无效
     */
    public static boolean validateToken(String token) {
        return parseToken(token) != null;
    }
}