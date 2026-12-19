package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.domain.model.SupportAttachmentKind;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportAttachmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SupportReportAttachmentJpaRepository
        extends JpaRepository<SupportReportAttachmentEntity, Long> {

    /**
     * Metadatos de los adjuntos, sin leer el contenido binario.
     */
    interface AttachmentMetadata {
        Long getId();
        Long getReportId();
        SupportAttachmentKind getKind();
        String getFileName();
        String getContentType();
        long getSizeBytes();
    }

    @Query("""
            SELECT a.id AS id,
                   a.reportId AS reportId,
                   a.kind AS kind,
                   a.fileName AS fileName,
                   a.contentType AS contentType,
                   a.sizeBytes AS sizeBytes
            FROM SupportReportAttachmentEntity a
            WHERE a.reportId IN :reportIds
            ORDER BY a.id ASC
            """)
    List<AttachmentMetadata> findMetadataByReportIdIn(
            @Param("reportIds") Collection<Long> reportIds
    );

    List<SupportReportAttachmentEntity> findAllByReportIdOrderByIdAsc(Long reportId);

    Optional<SupportReportAttachmentEntity> findByIdAndReportId(Long id, Long reportId);
}
