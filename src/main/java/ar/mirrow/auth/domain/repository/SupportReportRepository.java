package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.SupportReport;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import ar.mirrow.auth.domain.model.SupportReportStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SupportReportRepository {

    /**
     * Crea el reporte junto con sus adjuntos en una sola transacción.
     */
    SupportReport create(
            SupportReport report,
            List<SupportReportAttachment> attachments
    );

    /**
     * Actualiza el estado y los datos de revisión/envío.
     */
    SupportReport updateStatus(SupportReport report);

    Optional<SupportReport> findById(Long id);

    List<SupportReport> findByUserId(Long userId);

    List<SupportReport> findByStatusIn(Collection<SupportReportStatus> statuses);

    /**
     * Adjuntos sin contenido (solo metadatos) de los reportes indicados.
     */
    List<SupportReportAttachment> findAttachmentsMetadata(Collection<Long> reportIds);

    /**
     * Adjuntos con contenido de un reporte (para enviarlo por correo).
     */
    List<SupportReportAttachment> findAttachmentsWithData(Long reportId);

    Optional<SupportReportAttachment> findAttachment(Long reportId, Long attachmentId);
}
