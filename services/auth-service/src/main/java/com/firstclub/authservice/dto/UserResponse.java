package com.firstclub.authservice.dto;

import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.User;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public record UserResponse(
    UUID id,
    String email,
    String firstName,
    String lastName,
    String phoneNumber,
    Set<String> roles,
    Instant createdAt
) {
    public static UserResponse from(User user) {
        Set<String> roles = user.getRoles()
            .stream()
            .map(Role::getName)
            .map(Enum::name)
            .collect(Collectors.toUnmodifiableSet());

        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getPhoneNumber(),
            roles,
            user.getCreatedAt()
        );
    }
}
