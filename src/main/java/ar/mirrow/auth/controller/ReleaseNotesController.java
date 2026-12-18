package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.releasenotes.ReleaseSeenRequest;
import ar.mirrow.auth.application.dto.releasenotes.ReleaseSeenResponse;
import ar.mirrow.auth.application.service.releasenotes.ReleaseNotesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/release-notes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Novedades",
        description = "Última versión de las notas de versión vista por el usuario en cada aplicación"
)
public class ReleaseNotesController {

    private final ReleaseNotesService releaseNotesService;

    @Operation(
            summary = "Versiones vistas",
            description = "Devuelve, por aplicación, la última versión de novedades que vio el usuario autenticado"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Versiones vistas obtenidas correctamente"
            )
    })
    @GetMapping("/seen")
    public ResponseEntity<List<ReleaseSeenResponse>> findSeen(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                releaseNotesService.findSeen(
                        authentication.getName()
                )
        );
    }

    @Operation(
            summary = "Marcar novedades como vistas",
            description = "Registra la última versión de novedades que vio el usuario autenticado en la aplicación"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Versión registrada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Versión inválida"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "El usuario no tiene acceso a la aplicación"
            )
    })
    @PutMapping("/seen/{applicationCode}")
    public ResponseEntity<ReleaseSeenResponse> markSeen(
            Authentication authentication,
            @PathVariable String applicationCode,
            @Valid @RequestBody ReleaseSeenRequest request
    ) {

        return ResponseEntity.ok(
                releaseNotesService.markSeen(
                        authentication.getName(),
                        applicationCode,
                        request.version()
                )
        );
    }
}
