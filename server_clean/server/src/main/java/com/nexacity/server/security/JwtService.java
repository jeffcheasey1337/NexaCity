package com.nexacity.server.security;

import com.nexacity.server.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret:nexacity-super-secret-key-minimum-256-bits-long-string-here}")
    private String secret;

    private static final long ACCESS_TTL  = 1000L * 60 * 60 * 24;
    private static final long REFRESH_TTL = 1000L * 60 * 60 * 24 * 30;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateAccess(User user) {
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .claim("role", user.getRole().name())
            .claim("email", user.getEmail())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + ACCESS_TTL))
            .signWith(key())
            .compact();
    }

    public String generateRefresh(User user) {
        return Jwts.builder()
            .subject(String.valueOf(user.getId()))
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + REFRESH_TTL))
            .signWith(key())
            .compact();
    }

    public boolean isValid(String token) {
        try { getClaims(token); return true; }
        catch (Exception e) { return false; }
    }

    public String extractUserId(String token) {
        return getClaims(token).getSubject();
    }

    public long getRemainingTtlMs(String token) {
        return getClaims(token).getExpiration().getTime() - System.currentTimeMillis();
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
            .verifyWith(key())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}