package com.macro.mall.common.util;

import com.macro.mall.common.constant.AuthConstant;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具（写法对齐苍穹外卖 JwtUtil，便于你迁移已有经验）
 */
public final class JwtUtil {

    private JwtUtil() {
    }

    public static String createToken(Long userId, String username) {
        return createToken(userId, username, AuthConstant.CLIENT_ADMIN);
    }

    public static String createToken(Long userId, String username, String clientType) {
        Map<String, Object> claims = new HashMap<>(4);
        claims.put(AuthConstant.CLAIM_USER_ID, userId);
        claims.put(AuthConstant.CLAIM_USERNAME, username);
        claims.put(AuthConstant.CLAIM_CLIENT_TYPE, clientType);
        return createJWT(AuthConstant.JWT_SECRET, AuthConstant.JWT_EXPIRATION, claims);
    }

    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);
        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .signWith(signatureAlgorithm, secretKey.getBytes(StandardCharsets.UTF_8))
                .setExpiration(exp);
        return builder.compact();
    }

    public static Claims parseJWT(String secretKey, String token) {
        return Jwts.parser()
                .setSigningKey(secretKey.getBytes(StandardCharsets.UTF_8))
                .parseClaimsJws(token)
                .getBody();
    }

    public static Claims parseToken(String token) {
        return parseJWT(AuthConstant.JWT_SECRET, token);
    }

    public static String getUsername(Claims claims) {
        return claims.get(AuthConstant.CLAIM_USERNAME, String.class);
    }

    public static Long getUserId(Claims claims) {
        Object userId = claims.get(AuthConstant.CLAIM_USER_ID);
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        if (userId instanceof Long) {
            return (Long) userId;
        }
        return userId == null ? null : Long.valueOf(userId.toString());
    }

    public static String getClientType(Claims claims) {
        return claims.get(AuthConstant.CLAIM_CLIENT_TYPE, String.class);
    }
}
