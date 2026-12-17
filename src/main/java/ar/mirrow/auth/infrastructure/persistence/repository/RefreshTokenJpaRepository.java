package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenJpaRepository
        extends JpaRepository<RefreshTokenEntity, Long> {

    Optional<RefreshTokenEntity> findByTokenHash(
            String tokenHash
    );

    @Modifying
    @Query("""
            UPDATE RefreshTokenEntity r
            SET r.revoked = true
            WHERE r.tokenHash = :tokenHash
            """)
    void revokeByTokenHash(
            @Param("tokenHash") String tokenHash
    );

    @Modifying
    @Query("""
            UPDATE RefreshTokenEntity r
            SET r.revoked = true
            WHERE r.user.id = :userId
            """)
    void revokeAllByUserId(
            @Param("userId") Long userId
    );
}