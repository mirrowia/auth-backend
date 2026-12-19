package ar.mirrow.auth.application.dto.support;

import java.util.List;

/**
 * Datos para armar la ventana de reportes en el portal.
 *
 * @param reviewer     true si el usuario es ADMIN o SUPERADMIN en AUTH:
 *                     sus reportes se envían sin aprobación y puede revisar los de otros
 * @param applications aplicaciones que el usuario tiene asignadas
 */
public record SupportContextResponse(
        boolean reviewer,
        List<ApplicationOption> applications
) {

    public record ApplicationOption(
            String code,
            String name
    ) {
    }
}
