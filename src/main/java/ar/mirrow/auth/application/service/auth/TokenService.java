package ar.mirrow.auth.application.service.auth;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.application.exception.auth.InvalidRefreshTokenException;
import ar.mirrow.auth.domain.model.RefreshToken;
import ar.mirrow.auth.domain.repository.RefreshTokenRepository;
import ar.mirrow.auth.infrastructure.security.JwtService;
import ar.mirrow.auth.infrastructure.security.RefreshTokenGenerator;
import ar.mirrow.auth.infrastructure.security.TokenHashService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final TokenHashService tokenHashService;

    // ============================================================
    // ACCESS TOKEN
    // ============================================================

    public String generateAccessToken(
            String username,
            List<UserApplicationRoleResponse> applications
    ) {
        return jwtService.generateToken(
                username,
                applications
        );
    }

    // ============================================================
    // CREAR REFRESH TOKEN
    // ============================================================

    public String createRefreshToken(
            Long userId,
            Long applicationId
    ) {
        String rawToken =
                refreshTokenGenerator.generate();

        String tokenHash =
                tokenHashService.hash(rawToken);

        RefreshToken refreshToken =
                new RefreshToken(
                        null,
                        userId,
                        applicationId,
                        tokenHash,
                        LocalDateTime.now().plusDays(30),
                        false,
                        LocalDateTime.now()
                );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // ============================================================
    // OBTENER REFRESH TOKEN VÁLIDO
    // ============================================================

    public RefreshToken getValidRefreshToken(
            String rawToken
    ) {
        String tokenHash =
                tokenHashService.hash(rawToken);

        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new InvalidRefreshTokenException(
                                        "Refresh token inválido"
                                )
                        );

        if (refreshToken.revoked()) {
            throw new InvalidRefreshTokenException(
                    "Refresh token revocado"
            );
        }

        if (refreshToken.expiresAt()
                .isBefore(LocalDateTime.now())) {

            throw new InvalidRefreshTokenException(
                    "Refresh token expirado"
            );
        }

        return refreshToken;
    }

    // ============================================================
    // REVOCAR REFRESH TOKEN
    // ============================================================

    public void revokeRefreshToken(
            String rawToken
    ) {
        String tokenHash =
                tokenHashService.hash(rawToken);

        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new InvalidRefreshTokenException(
                                        "Refresh token inválido"
                                )
                        );

        if (refreshToken.revoked()) {
            throw new InvalidRefreshTokenException(
                    "Refresh token ya fue revocado"
            );
        }

        refreshTokenRepository.revokeByTokenHash(
                tokenHash
        );
    }
}