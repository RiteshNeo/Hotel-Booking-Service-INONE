package com.example.hotel.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${app.jwt.secret}") String configuredSecret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.key = buildKey(configuredSecret);
        this.expirationMs = expirationMs;
    }

    private SecretKey buildKey(String configuredSecret) {
        byte[] keyBytes;

        // Try Base64 first
        try {
            keyBytes = Base64.getDecoder().decode(configuredSecret);
        } catch (IllegalArgumentException ex) {
            // Not Base64 -> treat as raw text
            keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
        }

        // Ensure >= 32 bytes (HS256 requirement). If short, derive 256-bit key via SHA-256.
        if (keyBytes.length < 32) {
            try {
                MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
                keyBytes = sha256.digest(keyBytes); // 32 bytes
            } catch (Exception e) {
                throw new IllegalStateException("Unable to derive strong JWT key", e);
            }
        }

        return Keys.hmacShaKeyFor(keyBytes);
        // (If you want HS512 someday, keep same code; 32+ bytes works for HS256/384/512)
    }

    public String generateToken(String username, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .claims(Map.of("role", role))
                .issuedAt(new Date(now))
                .expiration(new Date(now + expirationMs))
                .signWith(key)
                .compact();
    }

    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload().getSubject();
    }

    public String extractRole(String token) {
        Object role = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload().get("role");
        return role == null ? null : role.toString();
    }

    public boolean isValid(String token, String expectedUsername) {
        var payload = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
        var sub = payload.getSubject();
        var exp = payload.getExpiration();
        return sub != null && sub.equals(expectedUsername) && exp.after(new Date());
    }
}
