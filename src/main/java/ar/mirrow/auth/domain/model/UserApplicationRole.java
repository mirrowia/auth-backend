package ar.mirrow.auth.domain.model;

public record UserApplicationRole(
        Long userId,
        Long applicationId,
        Long roleId
) {
}