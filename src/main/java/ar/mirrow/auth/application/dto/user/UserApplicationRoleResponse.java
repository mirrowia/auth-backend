package ar.mirrow.auth.application.dto.user;

public record UserApplicationRoleResponse(

        Long userId,
        String username,

        Long applicationId,
        String applicationName,
        String applicationCode,

        Long roleId,
        String roleName

) {}