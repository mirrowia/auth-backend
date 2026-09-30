package ar.mirrow.auth.application.dto.auth;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;

import java.util.List;

public record MeResponse(
        Long id,
        String username,
        String name,
        String lastName,
        String email,
        boolean enabled,
        List<UserApplicationRoleResponse> applications
) {
}