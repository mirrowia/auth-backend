package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

public record RefreshToken(
        Long id,
        Long userId,
        Long applicationId,
        String tokenHash,
        LocalDateTime expiresAt,
        boolean revoked,
        LocalDateTime createdAt
) {
}