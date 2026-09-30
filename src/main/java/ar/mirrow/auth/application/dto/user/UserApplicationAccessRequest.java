package ar.mirrow.auth.application.dto.user;

public record UserApplicationAccessRequest(
        Long applicationId,
        Long roleId
) {
}