package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.PasswordResetToken;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository {

    PasswordResetToken save(PasswordResetToken token);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void invalidateActiveTokens(Long userId, LocalDateTime now);

    void markAsUsed(Long tokenId, LocalDateTime usedAt);
}