package com.firstclub.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload for email and password login")
public record LoginRequest(
    @Schema(example = "ada@firstclub.test")
    @NotBlank
    @Email
    String email,

    @Schema(example = "Str0ng!Passw0rd")
    @NotBlank
    String password
) {
}
