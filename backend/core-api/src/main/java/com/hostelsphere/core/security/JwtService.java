package com.hostelsphere.core.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JwtService {

    @org.springframework.beans.factory.annotation.Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-ttl:3600}")
    private long accessTtlSeconds;

    @Value("${jwt.refresh-ttl:86400}")
    private long refreshTtlSeconds;

    @Value("${jwt.issuer:hostelsphere}")
    private String issuer;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(UUID userId, String email, List<String> roles) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(userId.toString())
            .claim("email", email)
            .claim("roles", roles)
            .issuer(issuer)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
            .signWith(key())
            .compact();
    }

    public String createRefreshToken(UUID userId) {
        Instant now = Instant.now();
        return Jwts.builder()
            .subject(userId.toString())
            .claim("type", "refresh")
            .issuer(issuer)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plusSeconds(refreshTtlSeconds)))
            .signWith(key())
            .compact();
    }

    public TokenPayload parseAccessToken(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(key())
            .build()
            .parseSignedClaims(token)
            .getPayload();
        if (!issuer.equals(claims.getIssuer())) return null;
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get("roles", List.class);
        return TokenPayload.builder()
            .userId(UUID.fromString(claims.getSubject()))
            .email(claims.get("email", String.class))
            .roles(roles != null ? roles : List.of())
            .build();
    }

    public UUID parseRefreshToken(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(key())
            .build()
            .parseSignedClaims(token)
            .getPayload();
        if (!"refresh".equals(claims.get("type"))) return null;
        return UUID.fromString(claims.getSubject());
    }

    @lombok.Data
    @lombok.Builder
    public static class TokenPayload {
        private UUID userId;
        private String email;
        private List<String> roles;
    }
}
