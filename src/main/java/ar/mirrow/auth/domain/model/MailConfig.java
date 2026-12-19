package ar.mirrow.auth.domain.model;

import java.time.LocalDateTime;

/**
 * Cuenta SMTP que envía los reportes. La contraseña se guarda cifrada.
 */
public record MailConfig(
        String host,
        int port,
        String username,
        String encryptedPassword,
        LocalDateTime updatedAt
) {
}
