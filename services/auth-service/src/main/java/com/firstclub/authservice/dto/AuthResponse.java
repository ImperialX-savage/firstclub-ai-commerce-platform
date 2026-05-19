package com.firstclub.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Authentication token response")
public record AuthResponse(
    String tokenType,
    String accessToken,
    long expiresInSeconds,
    String refreshToken,
    UserResponse user
) {
    public static AuthResponse bearer(String accessToken, long expiresInSeconds, String refreshToken, UserResponse user) {
        return new AuthResponse("Bearer", accessToken, expiresInSeconds, refreshToken, user);
    }
}
