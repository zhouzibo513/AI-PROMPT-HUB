package com.nuaa.ai_prompthub.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

// JWT 工具类（JJWT 0.12.x API）
// 责任：生成和解析 JWT Token，封装签名密钥和过期策略，供认证过滤器和认证服务使用。
@Component
@Getter
public class JwtTokenUtil {

    private final SecretKey key;
    private final long expirationMs;
    private final String prefix;
    private final String header;

    public JwtTokenUtil(
        @Value("${jwt.secret}") String base64Secret,
        @Value("${jwt.expiration}") long expirationMs,
        @Value("${jwt.prefix}") String prefix,
        @Value("${jwt.header}") String header
    ) {
        // 使用 JJWT Key 解析 base64 字符串
        this.key = Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(base64Secret));
        this.expirationMs = expirationMs;
        this.prefix = prefix == null ? "Bearer" : prefix;
        this.header = header == null ? "Authorization" : header;
    }

    // 生成包含用户ID和用户名的 Token（0.12.x API: signWith(key) 自动根据密钥类型选择算法）
    public String generateToken(Long userId, String username, Map<String, Object> extraClaims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        io.jsonwebtoken.JwtBuilder builder = Jwts.builder()
            .subject(String.valueOf(userId))
            .issuedAt(now)
            .expiration(expiryDate)
            .claim("username", username);

        if (extraClaims != null && !extraClaims.isEmpty()) {
            builder.claims(extraClaims);
        }

        builder.signWith(key); // 0.12.x: 密钥类型自动决定 HS256

        return prefix + " " + builder.compact();
    }

    // 解析 Token，返回 Claims（0.12.x API: parser() → verifyWith() → parseSignedClaims()）
    public Claims parseToken(String token) {
        if (token == null) return null;
        if (token.startsWith(prefix + " ")) {
            token = token.substring((prefix + " ").length());
        }
        Jws<Claims> jws = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token);
        return jws.getPayload(); // 0.12.x: getPayload() 替代 getBody()
    }

    // 从 token 中取得用户 ID
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        String sub = claims.getSubject();
        return sub == null ? null : Long.valueOf(sub);
    }

    // 从 token 中取得用户名
    public String getUsernameFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        return claims.get("username", String.class);
    }

    // 检查是否过期
    public boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return true;
        Date exp = claims.getExpiration();
        return exp == null || exp.before(new Date());
    }
}
