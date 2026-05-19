package com.firstclub.authservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.firstclub.authservice.config.AuthProperties;
import com.firstclub.authservice.dto.AuthResponse;
import com.firstclub.authservice.dto.SignupRequest;
import com.firstclub.authservice.entity.RefreshToken;
import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.RoleName;
import com.firstclub.authservice.entity.User;
import com.firstclub.authservice.repository.RoleRepository;
import com.firstclub.authservice.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private RefreshTokenService refreshTokenService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtService jwtService = new JwtService(new AuthProperties(
            "firstclub-ai-commerce-platform",
            "test-secret-with-at-least-thirty-two-bytes",
            900,
            604800
        ));
        authService = new AuthService(
            userRepository,
            roleRepository,
            passwordEncoder,
            authenticationManager,
            jwtService,
            refreshTokenService
        );
    }

    @Test
    void signupNormalizesEmailHashesPasswordAndAssignsCustomerRole() {
        Role role = new Role(RoleName.CUSTOMER, "Customer");
        SignupRequest request = new SignupRequest(
            "ADA@FIRSTCLUB.TEST",
            "Str0ng!Passw0rd",
            "Ada",
            "Lovelace",
            "+919876543210"
        );

        when(userRepository.existsByEmailIgnoreCase("ada@firstclub.test")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("+919876543210")).thenReturn(false);
        when(roleRepository.findByName(RoleName.CUSTOMER)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("Str0ng!Passw0rd")).thenReturn("$2a$12$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(refreshTokenService.issue(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return new RefreshTokenService.IssuedRefreshToken(
                "refresh-token",
                new RefreshToken(user, "token-hash", Instant.now().plusSeconds(604800))
            );
        });

        AuthResponse response = authService.signup(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertThat(savedUser.getEmail()).isEqualTo("ada@firstclub.test");
        assertThat(savedUser.getPasswordHash()).isEqualTo("$2a$12$encoded");
        assertThat(savedUser.getRoles()).extracting(Role::getName).containsExactly(RoleName.CUSTOMER);
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        verify(authenticationManager, never()).authenticate(any());
    }
}
