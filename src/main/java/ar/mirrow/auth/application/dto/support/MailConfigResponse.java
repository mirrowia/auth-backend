package ar.mirrow.auth.application.dto.support;

import java.time.LocalDateTime;

/**
 * Configuración SMTP sin la contraseña.
 */
public record MailConfigResponse(
        boolean configured,
        String host,
        Integer port,
        String username,
        LocalDateTime updatedAt
) {
}
