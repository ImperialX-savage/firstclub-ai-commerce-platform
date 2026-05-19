package com.firstclub.authservice.service;

import com.firstclub.authservice.dto.AuthResponse;
import com.firstclub.authservice.dto.LoginRequest;
import com.firstclub.authservice.dto.SignupRequest;
import com.firstclub.authservice.dto.UserResponse;
import com.firstclub.authservice.entity.RefreshToken;
import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.RoleName;
import com.firstclub.authservice.entity.User;
import com.firstclub.authservice.exception.ConflictException;
import com.firstclub.authservice.exception.ResourceNotFoundException;
import com.firstclub.authservice.repository.RoleRepository;
import com.firstclub.authservice.repository.UserRepository;
import com.firstclub.authservice.service.RefreshTokenService.IssuedRefreshToken;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        RefreshTokenService refreshTokenService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String email = normalizeEmail(request.email());
        String phoneNumber = blankToNull(request.phoneNumber());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email is already registered");
        }
        if (phoneNumber != null && userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ConflictException("Phone number is already registered");
        }

        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
            .orElseThrow(() -> new ResourceNotFoundException("Default customer role is not configured"));

        User user = new User(
            email,
            passwordEncoder.encode(request.password()),
            request.firstName().trim(),
            request.lastName().trim(),
            phoneNumber
        );
        user.addRole(customerRole);

        User savedUser = userRepository.save(user);
        log.info("Created customer account userId={} email={}", savedUser.getId(), savedUser.getEmail());
        return issueAuthResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));

        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User was authenticated but not found"));

        log.info("Authenticated userId={} email={}", user.getId(), user.getEmail());
        return issueAuthResponse(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        IssuedRefreshToken issuedRefreshToken = refreshTokenService.rotate(rawRefreshToken);
        RefreshToken refreshToken = issuedRefreshToken.refreshToken();
        User user = refreshToken.getUser();

        log.info("Rotated refresh token for userId={}", user.getId());
        String accessToken = jwtService.generateAccessToken(user);
        return AuthResponse.bearer(
            accessToken,
            jwtService.accessTokenTtlSeconds(),
            issuedRefreshToken.rawToken(),
            UserResponse.from(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserResponse.from(user);
    }

    private AuthResponse issueAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        IssuedRefreshToken refreshToken = refreshTokenService.issue(user);
        return AuthResponse.bearer(
            accessToken,
            jwtService.accessTokenTtlSeconds(),
            refreshToken.rawToken(),
            UserResponse.from(user)
        );
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
