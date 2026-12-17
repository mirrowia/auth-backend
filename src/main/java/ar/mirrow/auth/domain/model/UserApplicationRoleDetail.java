package ar.mirrow.auth.domain.model;

public record UserApplicationRoleDetail(
        Long userId,
        String username,
        Long applicationId,
        String applicationName,
        String applicationCode,
        Long roleId,
        String roleName
) {}