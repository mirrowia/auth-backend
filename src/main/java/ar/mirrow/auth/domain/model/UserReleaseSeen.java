package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

public record UserReleaseSeen(
        Long id,
        Long userId,
        Long applicationId,
        String applicationCode,
        String lastSeenVersion,
        LocalDateTime seenAt
) {
}
