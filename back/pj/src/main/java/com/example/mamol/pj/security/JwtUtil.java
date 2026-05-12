package com.example.mamol.pj.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;          // HMAC 签名密钥

    @Value("${jwt.expiration-ms}")
    private long expirationMs;      // Token 有效期（毫秒）

    // 构建签名密钥
    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    // 生成 Token，写入 username、role、userId、company
    public String generate(String username, String role, Long userId, String company) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("id", userId)
                .claim("company", company)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key())
                .compact();
    }

    // 解析 Token，失败返回 null
    public Claims validate(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
