package com.firstclub.authservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for customer signup")
public record SignupRequest(
    @Schema(example = "ada@firstclub.test")
    @NotBlank
    @Email
    @Size(max = 255)
    String email,

    @Schema(example = "Str0ng!Passw0rd")
    @NotBlank
    @Size(min = 12, max = 128)
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$",
        message = "must contain uppercase, lowercase, number, and special character"
    )
    String password,

    @Schema(example = "Ada")
    @NotBlank
    @Size(max = 100)
    String firstName,

    @Schema(example = "Lovelace")
    @NotBlank
    @Size(max = 100)
    String lastName,

    @Schema(example = "+919876543210")
    @Pattern(regexp = "^\\+?[1-9]\\d{7,14}$", message = "must be a valid E.164-style phone number")
    String phoneNumber
) {
}
