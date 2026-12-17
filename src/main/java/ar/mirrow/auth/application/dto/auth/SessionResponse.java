package ar.mirrow.auth.application.dto.auth;

public record SessionResponse(
        boolean authenticated,
        String username
) {}
