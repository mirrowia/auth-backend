package ar.mirrow.auth.application.service.auth;

public record TokenResult(
        String accessToken,
        String refreshToken
) {
}