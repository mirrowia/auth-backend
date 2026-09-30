package ar.mirrow.auth.application.dto.auth;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;

import java.util.List;

public record LoginResponse(
        List<UserApplicationRoleResponse> applications
) {
}