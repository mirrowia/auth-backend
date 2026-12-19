package ar.mirrow.auth.application.dto.support;

import jakarta.validation.constraints.Size;

public record SupportReportRejectRequest(
        @Size(max = 1000, message = "El motivo no puede superar los 1000 caracteres")
        String reason
) {
}
