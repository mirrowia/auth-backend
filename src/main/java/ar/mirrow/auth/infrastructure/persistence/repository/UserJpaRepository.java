package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserJpaRepository
        extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Transactional
    @Modifying
    @Query("""
    UPDATE UserEntity u
       SET u.lastLogin = :lastLogin
     WHERE u.id = :userId
    """)
    void updateLastLogin(
            @Param("userId") Long userId,
            @Param("lastLogin") LocalDateTime lastLogin
    );
}