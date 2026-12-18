package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.UserReleaseSeenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserReleaseSeenJpaRepository
        extends JpaRepository<UserReleaseSeenEntity, Long> {

    @Query("""
            SELECT s
            FROM UserReleaseSeenEntity s
            JOIN FETCH s.application
            WHERE s.user.id = :userId
            """)
    List<UserReleaseSeenEntity> findAllByUserId(
            @Param("userId") Long userId
    );

    @Query("""
            SELECT s
            FROM UserReleaseSeenEntity s
            JOIN FETCH s.application
            WHERE s.user.id = :userId
              AND s.application.id = :applicationId
            """)
    Optional<UserReleaseSeenEntity> findByUserIdAndApplicationId(
            @Param("userId") Long userId,
            @Param("applicationId") Long applicationId
    );
}
