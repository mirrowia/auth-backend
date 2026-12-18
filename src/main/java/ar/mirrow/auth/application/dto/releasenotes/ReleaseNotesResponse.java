package ar.mirrow.auth.application.dto.releasenotes;

import java.util.List;

/**
 * Novedades de la aplicación. Mismo formato que release-notes.json
 * para que el portal de Auth y el frontend lo lean sin cambios.
 */
public record ReleaseNotesResponse(
        String aplicacion,
        List<Version> versiones
) {

    public record Version(
            String version,
            String fecha,
            List<Cambio> cambios
    ) {
    }

    public record Cambio(
            String tipo,
            String texto
    ) {
    }
}
