package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.releasenotes.ReleaseNotesResponse;
import ar.mirrow.auth.application.service.releasenotes.PublishedReleaseNotesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Novedades publicadas de Auth. Endpoint público (ver SecurityConfig):
 * lo consultan el portal y el historial de la versión del pie, también
 * sin sesión (por ejemplo, desde el login).
 */
@RestController
@RequestMapping("/api/release-notes")
@RequiredArgsConstructor
@Tag(
        name = "Novedades publicadas",
        description = "Versiones de la aplicación y sus cambios (público, solo lectura)"
)
public class PublishedReleaseNotesController {

    private final PublishedReleaseNotesService service;

    @Operation(
            summary = "Obtener novedades",
            description = "Devuelve las versiones de la más nueva a la más vieja con sus cambios visibles."
    )
    @GetMapping
    public ResponseEntity<ReleaseNotesResponse> obtenerNovedades() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noCache())
                .body(service.obtenerNovedades());
    }
}
