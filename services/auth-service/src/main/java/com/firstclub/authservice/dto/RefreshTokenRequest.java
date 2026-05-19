package com.firstclub.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload for rotating a refresh token")
public record RefreshTokenRequest(
    @Schema(example = "f7c0c5ac-aa2f-4246-b4a3-a2104d4ac2ad.cCZpb2k9tKyQj...")
    @NotBlank
    String refreshToken
) {
}
