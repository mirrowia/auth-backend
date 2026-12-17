package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenJpaRepository
        extends JpaRepository<PasswordResetTokenEntity, Long> {

    Optional<PasswordResetTokenEntity> findByTokenHash(String tokenHash);

    @Transactional
    @Modifying
    @Query("""
        UPDATE PasswordResetTokenEntity t
           SET t.usedAt = :usedAt
         WHERE t.user.id = :userId
           AND t.usedAt IS NULL
           AND t.expiresAt > :now
    """)
    void invalidateActiveTokens(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now,
            @Param("usedAt") LocalDateTime usedAt
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE PasswordResetTokenEntity t
           SET t.usedAt = :usedAt
         WHERE t.id = :tokenId
    """)
    void markAsUsed(
            @Param("tokenId") Long tokenId,
            @Param("usedAt") LocalDateTime usedAt
    );
}