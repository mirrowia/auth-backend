package ar.mirrow.auth.domain.model;

/**
 * Adjunto de un reporte. En los listados {@code data} es null:
 * el contenido solo se carga para descargarlo o enviarlo.
 */
public record SupportReportAttachment(
        Long id,
        Long reportId,
        SupportAttachmentKind kind,
        String fileName,
        String contentType,
        long sizeBytes,
        byte[] data
) {
}
