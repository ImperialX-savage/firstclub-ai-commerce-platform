package com.firstclub.authservice.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "auth.jwt")
public record AuthProperties(
    @NotBlank String issuer,
    @NotBlank String secret,
    @Min(60) long accessTokenTtl,
    @Min(300) long refreshTokenTtl
) {
}
