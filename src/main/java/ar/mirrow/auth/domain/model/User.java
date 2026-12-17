package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

public record User(
        Long id,
        String name,
        String lastName,
        String email,
        String username,
        String password,
        boolean enabled,
        LocalDateTime lastLogin,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}