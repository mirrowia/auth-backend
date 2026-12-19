package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

/**
 * Reporte de problema o consulta/solicitud creado desde el portal.
 * Los datos del usuario, la aplicación y el revisor se incluyen
 * desnormalizados para mostrarlos y armar el correo.
 */
public record SupportReport(
        Long id,
        Long userId,
        String username,
        String userFullName,
        String userEmail,
        Long applicationId,
        String applicationCode,
        String applicationName,
        SupportReportType type,
        String message,
        SupportReportStatus status,
        String logsError,
        LocalDateTime createdAt,
        Long reviewedById,
        String reviewedByUsername,
        LocalDateTime reviewedAt,
        String rejectionReason,
        LocalDateTime sentAt,
        String sendError
) {
}
