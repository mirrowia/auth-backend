package ar.mirrow.auth.application.service.auth;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;

import java.util.List;

public record LoginResult(
        String accessToken,
        List<UserApplicationRoleResponse> applications
) {
}