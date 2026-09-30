package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    RefreshToken save(RefreshToken refreshToken);

    void revokeByTokenHash(String tokenHash);

    void revokeAllByUserId(Long userId);
}