package com.example.securitystarter.jwt;

import com.example.securitystarter.config.SecurityProperties;
import com.example.securitystarter.principal.AuthenticatedUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

public class JwtTokenService {

    private final SecurityProperties securityProperties;
    private final SecretKey secretKey;

    public JwtTokenService(SecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
        this.secretKey = Keys.hmacShaKeyFor(securityProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username, List<String> roles) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(securityProperties.getTokenExpiryMinutes(), ChronoUnit.MINUTES);

        return Jwts.builder()
                .issuer(securityProperties.getIssuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .subject(username)
                .claim("userId", userId)
                .claim("username", username)
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public AuthenticatedUser toAuthenticatedUser(String token) {
        Claims claims = parseClaims(token);
        Long userId = claims.get("userId", Long.class);
        String username = claims.get("username", String.class);
        List<String> roles = claims.get("roles", List.class);
        return new AuthenticatedUser(userId, username, roles);
    }

    public long getExpirySeconds() {
        return securityProperties.getTokenExpiryMinutes() * 60;
    }
}
