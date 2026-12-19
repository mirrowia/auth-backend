package ar.mirrow.auth.application.dto.support;

import java.util.List;

/**
 * Datos para armar la ventana de reportes en el portal.
 *
 * @param reviewer     true si el usuario es ADMIN o SUPERADMIN en AUTH:
 *                     sus reportes se envían sin aprobación y puede revisar los de otros
 * @param mailConfigured true si hay una cuenta de correo cargada en mail_config;
 *                       sin ella no se pueden crear ni enviar reportes
 * @param applications aplicaciones que el usuario tiene asignadas
 */
public record SupportContextResponse(
        boolean reviewer,
        boolean mailConfigured,
        List<ApplicationOption> applications
) {

    public record ApplicationOption(
            String code,
            String name
    ) {
    }
}
