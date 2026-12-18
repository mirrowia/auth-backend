package ar.mirrow.auth.domain.model;

/** Cambio de una versión. tipo: nuevo | mejora | correccion. */
public record ReleaseChange(
        String tipo,
        String texto
) {
}
