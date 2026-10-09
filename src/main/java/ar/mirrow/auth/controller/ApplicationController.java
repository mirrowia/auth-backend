package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.application.ApplicationCreateRequest;
import ar.mirrow.auth.application.dto.application.ApplicationResponse;
import ar.mirrow.auth.application.dto.application.ApplicationUpdateRequest;
import ar.mirrow.auth.application.service.application.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('APP_AUTH') and hasRole('SUPERADMIN')")
@RequiredArgsConstructor
@Tag(
        name = "Gestión de Aplicaciones",
        description = "Operaciones de administración de aplicaciones"
)
public class ApplicationController {

    private final ApplicationService applicationService;

    @Operation(
            summary = "Crear aplicación",
            description = "Crea una nueva aplicación"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Aplicación creada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El código ya existe"
            )
    })
    @PostMapping
    public ResponseEntity<ApplicationResponse> create(
            @Valid @RequestBody ApplicationCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        applicationService.create(request)
                );
    }

    @Operation(
            summary = "Listar aplicaciones",
            description = "Obtiene todas las aplicaciones"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Aplicaciones obtenidas correctamente"
    )
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> findAll() {

        return ResponseEntity.ok(
                applicationService.findAll()
        );
    }

    @Operation(
            summary = "Obtener aplicación",
            description = "Obtiene una aplicación por su identificador"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Aplicación encontrada"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Aplicación no encontrada"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> findById(
            @Parameter(
                    description = "Identificador de la aplicación",
                    example = "1"
            )
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                applicationService.findById(id)
        );
    }

    @Operation(
            summary = "Listar aplicaciones habilitadas",
            description = "Obtiene únicamente las aplicaciones habilitadas"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Aplicaciones habilitadas obtenidas correctamente"
    )
    @GetMapping("/enabled")
    public ResponseEntity<List<ApplicationResponse>> findAllEnabled() {

        return ResponseEntity.ok(
                applicationService.findAllEnabled()
        );
    }

    @Operation(
            summary = "Actualizar aplicación",
            description = "Actualiza los datos de una aplicación"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Aplicación actualizada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Aplicación no encontrada"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El código ya existe"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationResponse> update(
            @Parameter(
                    description = "Identificador de la aplicación",
                    example = "1"
            )
            @PathVariable Long id,

            @Valid @RequestBody ApplicationUpdateRequest request
    ) {

        return ResponseEntity.ok(
                applicationService.update(
                        id,
                        request
                )
        );
    }

    @Operation(
            summary = "Deshabilitar aplicación",
            description = "Deshabilita una aplicación sin eliminarla físicamente"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Aplicación deshabilitada correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Aplicación no encontrada"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(
                    description = "Identificador de la aplicación",
                    example = "1"
            )
            @PathVariable Long id
    ) {

        applicationService.delete(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}