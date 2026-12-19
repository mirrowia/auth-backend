package ar.mirrow.auth.application.dto.support;

import java.time.LocalDateTime;
import java.util.List;

public record SupportReportResponse(
        Long id,
        String applicationCode,
        String applicationName,
        String type,
        String message,
        String status,
        LocalDateTime createdAt,
        String username,
        String userFullName,
        String reviewedBy,
        LocalDateTime reviewedAt,
        String rejectionReason,
        LocalDateTime sentAt,
        String sendError,
        String logsError,
        List<Attachment> attachments
) {

    public record Attachment(
            Long id,
            String kind,
            String fileName,
            String contentType,
            long sizeBytes
    ) {
    }
}
