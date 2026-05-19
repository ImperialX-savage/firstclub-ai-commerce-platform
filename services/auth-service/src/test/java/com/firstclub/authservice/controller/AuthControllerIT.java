package com.firstclub.authservice.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.firstclub.authservice.dto.AuthResponse;
import com.firstclub.authservice.dto.LoginRequest;
import com.firstclub.authservice.dto.RefreshTokenRequest;
import com.firstclub.authservice.dto.SignupRequest;
import com.firstclub.authservice.dto.UserResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("auth.jwt.secret", () -> "integration-secret-with-at-least-thirty-two-bytes");
        registry.add("auth.jwt.issuer", () -> "firstclub-ai-commerce-platform");
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void signupLoginRefreshAndMeFlow() {
        String email = "user-" + UUID.randomUUID() + "@firstclub.test";
        SignupRequest signupRequest = new SignupRequest(
            email,
            "Str0ng!Passw0rd",
            "Ada",
            "Lovelace",
            "+919" + String.format("%09d", Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 1_000_000_000L))
        );

        ResponseEntity<AuthResponse> signupResponse = restTemplate.postForEntity(
            url("/api/v1/auth/signup"),
            signupRequest,
            AuthResponse.class
        );

        assertThat(signupResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(signupResponse.getBody()).isNotNull();
        assertThat(signupResponse.getBody().accessToken()).isNotBlank();
        assertThat(signupResponse.getBody().refreshToken()).isNotBlank();
        assertThat(signupResponse.getBody().user().roles()).containsExactly("CUSTOMER");

        ResponseEntity<AuthResponse> loginResponse = restTemplate.postForEntity(
            url("/api/v1/auth/login"),
            new LoginRequest(email, "Str0ng!Passw0rd"),
            AuthResponse.class
        );

        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody()).isNotNull();
        assertThat(loginResponse.getBody().accessToken()).isNotBlank();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(loginResponse.getBody().accessToken());
        ResponseEntity<UserResponse> meResponse = restTemplate.exchange(
            url("/api/v1/auth/me"),
            HttpMethod.GET,
            new HttpEntity<>(headers),
            UserResponse.class
        );

        assertThat(meResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(meResponse.getBody()).isNotNull();
        assertThat(meResponse.getBody().email()).isEqualTo(email);

        ResponseEntity<AuthResponse> refreshResponse = restTemplate.postForEntity(
            url("/api/v1/auth/refresh"),
            new RefreshTokenRequest(loginResponse.getBody().refreshToken()),
            AuthResponse.class
        );

        assertThat(refreshResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(refreshResponse.getBody()).isNotNull();
        assertThat(refreshResponse.getBody().accessToken()).isNotBlank();
        assertThat(refreshResponse.getBody().refreshToken()).isNotEqualTo(loginResponse.getBody().refreshToken());
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
