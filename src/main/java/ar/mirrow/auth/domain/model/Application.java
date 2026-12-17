package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

public record Application(
        Long id,
        String name,
        String code,
        String description,
        boolean enabled,
        LocalDateTime createdAt
) {
}