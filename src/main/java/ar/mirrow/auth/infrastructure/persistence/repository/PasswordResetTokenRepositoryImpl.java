package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.PasswordResetTokenMapper;
import ar.mirrow.auth.domain.model.PasswordResetToken;
import ar.mirrow.auth.domain.repository.PasswordResetTokenRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.PasswordResetTokenEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PasswordResetTokenRepositoryImpl
        implements PasswordResetTokenRepository {

    private final PasswordResetTokenJpaRepository jpaRepository;
    private final PasswordResetTokenMapper passwordResetTokenMapper;
    private final UserJpaRepository userJpaRepository;

    @Override
    public PasswordResetToken save(PasswordResetToken token) {

        PasswordResetTokenEntity entity =
                passwordResetTokenMapper.toEntity(token);

        entity.setUser(
                userJpaRepository.getReferenceById(token.userId())
        );

        PasswordResetTokenEntity saved =
                jpaRepository.save(entity);

        return passwordResetTokenMapper.toDomain(saved);
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(
            String tokenHash
    ) {

        return jpaRepository.findByTokenHash(tokenHash)
                .map(passwordResetTokenMapper::toDomain);
    }

    @Override
    public void invalidateActiveTokens(
            Long userId,
            LocalDateTime now
    ) {

        jpaRepository.invalidateActiveTokens(
                userId,
                now,
                now
        );
    }

    @Override
    public void markAsUsed(
            Long tokenId,
            LocalDateTime usedAt
    ) {

        jpaRepository.markAsUsed(
                tokenId,
                usedAt
        );
    }
}