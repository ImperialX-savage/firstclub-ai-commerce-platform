package com.firstclub.authservice.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.firstclub.authservice.config.AuthProperties;
import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.RoleName;
import com.firstclub.authservice.entity.User;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(new AuthProperties(
        "firstclub-ai-commerce-platform",
        "test-secret-with-at-least-thirty-two-bytes",
        900,
        604800
    ));

    @Test
    void generateAccessTokenCreatesValidTokenWithSubject() {
        User user = new User(
            "ada@firstclub.test",
            "$2a$12$hash",
            "Ada",
            "Lovelace",
            "+919876543210"
        );
        user.addRole(new Role(RoleName.CUSTOMER, "Customer"));

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractSubject(token)).isEqualTo("ada@firstclub.test");
        assertThat(jwtService.accessTokenTtlSeconds()).isEqualTo(900);
    }
}
