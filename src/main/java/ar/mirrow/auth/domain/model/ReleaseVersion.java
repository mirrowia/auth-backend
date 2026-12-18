package ar.mirrow.auth.domain.model;

import java.time.LocalDate;
import java.util.List;

/** Versión publicada de la aplicación con sus cambios visibles, en orden. */
public record ReleaseVersion(
        String version,
        LocalDate fecha,
        List<ReleaseChange> cambios
) {
}
