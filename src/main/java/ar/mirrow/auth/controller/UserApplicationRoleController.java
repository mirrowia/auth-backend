package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleCreateRequest;
import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.application.service.user.UserApplicationRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-application-roles")
@PreAuthorize("hasAuthority('APP_AUTH') and hasRole('SUPERADMIN')")
@RequiredArgsConstructor
@Tag(
        name = "Asignación de roles",
        description = "Gestión de usuarios, aplicaciones y roles"
)
@SecurityRequirement(name = "bearerAuth")
public class UserApplicationRoleController {

    private final UserApplicationRoleService service;

    // ============================================================
    // ASIGNAR ROL
    // ============================================================

    @Operation(
            summary = "Asignar un rol a un usuario",
            description =
                    "Asigna un rol específico a un usuario dentro de una aplicación"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Rol asignado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description =
                            "Usuario, aplicación o rol no encontrado"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description =
                            "La asignación ya existe"
            )
    })
    @PostMapping
    public ResponseEntity<UserApplicationRoleResponse> assign(
            @Valid @RequestBody
            UserApplicationRoleCreateRequest request
    ) {

        UserApplicationRoleResponse response =
                service.assign(request);

        return ResponseEntity
                .status(201)
                .body(response);
    }

    // ============================================================
    // LISTAR POR USUARIO
    // ============================================================

    @Operation(
            summary = "Obtener las asignaciones de un usuario",
            description =
                    "Obtiene todas las aplicaciones y roles asignados a un usuario"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones obtenidas correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuario no encontrado"
            )
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserApplicationRoleResponse>>
    findByUserId(

            @Parameter(
                    description = "ID del usuario",
                    example = "1"
            )
            @PathVariable Long userId

    ) {

        return ResponseEntity.ok(
                service.findByUserId(userId)
        );
    }

    // ============================================================
    // LISTAR POR APLICACIÓN
    // ============================================================

    @Operation(
            summary = "Obtener las asignaciones de una aplicación",
            description =
                    "Obtiene todos los usuarios y roles asociados a una aplicación"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Asignaciones obtenidas correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Aplicación no encontrada"
            )
    })
    @GetMapping("/application/{applicationId}")
    public ResponseEntity<List<UserApplicationRoleResponse>>
    findByApplicationId(

            @Parameter(
                    description = "ID de la aplicación",
                    example = "1"
            )
            @PathVariable Long applicationId

    ) {

        return ResponseEntity.ok(
                service.findByApplicationId(applicationId)
        );
    }

    // ============================================================
    // ELIMINAR ASIGNACIÓN
    // ============================================================

    @Operation(
            summary = "Eliminar una asignación",
            description =
                    "Elimina la relación entre un usuario, una aplicación y un rol"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Asignación eliminada correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "La asignación no existe"
            )
    })
    @DeleteMapping
    public ResponseEntity<Void> delete(

            @Parameter(
                    description = "ID del usuario",
                    example = "1"
            )
            @RequestParam Long userId,

            @Parameter(
                    description = "ID de la aplicación",
                    example = "1"
            )
            @RequestParam Long applicationId,

            @Parameter(
                    description = "ID del rol",
                    example = "1"
            )
            @RequestParam Long roleId

    ) {

        service.delete(
                userId,
                applicationId,
                roleId
        );

        return ResponseEntity.noContent().build();
    }
}