package com.firstclub.authservice.service;

import com.firstclub.authservice.config.AuthProperties;
import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final AuthProperties authProperties;
    private final SecretKey signingKey;

    public JwtService(AuthProperties authProperties) {
        this.authProperties = authProperties;
        this.signingKey = Keys.hmacShaKeyFor(authProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(authProperties.accessTokenTtl());
        List<String> roles = user.getRoles()
            .stream()
            .map(Role::getName)
            .map(Enum::name)
            .sorted()
            .toList();

        return Jwts.builder()
            .issuer(authProperties.issuer())
            .subject(user.getEmail())
            .claim("userId", user.getId().toString())
            .claim("roles", roles)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .signWith(signingKey)
            .compact();
    }

    public String extractSubject(String token) {
        return parseClaims(token).getSubject();
    }

    public boolean isValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public long accessTokenTtlSeconds() {
        return authProperties.accessTokenTtl();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
            .verifyWith(signingKey)
            .requireIssuer(authProperties.issuer())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}
