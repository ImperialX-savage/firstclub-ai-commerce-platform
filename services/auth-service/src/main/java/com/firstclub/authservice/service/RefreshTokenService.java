package com.firstclub.authservice.service;

import com.firstclub.authservice.config.AuthProperties;
import com.firstclub.authservice.entity.RefreshToken;
import com.firstclub.authservice.entity.User;
import com.firstclub.authservice.exception.InvalidTokenException;
import com.firstclub.authservice.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthProperties authProperties;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, AuthProperties authProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authProperties = authProperties;
    }

    @Transactional
    public IssuedRefreshToken issue(User user) {
        String rawToken = generateRawToken();
        RefreshToken refreshToken = new RefreshToken(
            user,
            hash(rawToken),
            Instant.now().plusSeconds(authProperties.refreshTokenTtl())
        );
        refreshTokenRepository.save(refreshToken);
        return new IssuedRefreshToken(rawToken, refreshToken);
    }

    @Transactional
    public IssuedRefreshToken rotate(String rawToken) {
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(hash(rawToken))
            .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));

        if (!existingToken.isActive(Instant.now())) {
            throw new InvalidTokenException("Refresh token is expired or revoked");
        }

        existingToken.revoke();
        return issue(existingToken.getUser());
    }

    @Transactional
    public int deleteExpiredTokens(Instant cutoff) {
        return refreshTokenRepository.deleteExpiredTokens(cutoff);
    }

    private String generateRawToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return UUID.randomUUID() + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable", ex);
        }
    }

    public record IssuedRefreshToken(String rawToken, RefreshToken refreshToken) {
    }
}
