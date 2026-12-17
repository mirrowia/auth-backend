package ar.mirrow.auth.application.dto.user;

import java.time.LocalDateTime;

public record UserResponse(

        Long id,

        String name,

        String lastName,

        String email,

        String username,

        boolean enabled,

        LocalDateTime lastLogin,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}