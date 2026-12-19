package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.domain.model.SupportReportStatus;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SupportReportJpaRepository
        extends JpaRepository<SupportReportEntity, Long> {

    @Query("""
            SELECT r
            FROM SupportReportEntity r
            JOIN FETCH r.user
            JOIN FETCH r.application
            LEFT JOIN FETCH r.reviewedBy
            WHERE r.id = :id
            """)
    Optional<SupportReportEntity> findDetailedById(
            @Param("id") Long id
    );

    @Query("""
            SELECT r
            FROM SupportReportEntity r
            JOIN FETCH r.user
            JOIN FETCH r.application
            LEFT JOIN FETCH r.reviewedBy
            WHERE r.user.id = :userId
            ORDER BY r.createdAt DESC
            """)
    List<SupportReportEntity> findAllByUserId(
            @Param("userId") Long userId
    );

    @Query("""
            SELECT r
            FROM SupportReportEntity r
            JOIN FETCH r.user
            JOIN FETCH r.application
            LEFT JOIN FETCH r.reviewedBy
            WHERE r.status IN :statuses
            ORDER BY r.createdAt ASC
            """)
    List<SupportReportEntity> findAllByStatusIn(
            @Param("statuses") Collection<SupportReportStatus> statuses
    );
}
