package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.role.RoleCreateRequest;
import ar.mirrow.auth.application.dto.role.RoleResponse;
import ar.mirrow.auth.application.dto.role.RoleUpdateRequest;
import ar.mirrow.auth.application.service.role.RoleService;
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
@RequestMapping("/api/roles")
@PreAuthorize("hasAuthority('APP_AUTH') and hasRole('SUPERADMIN')")
@RequiredArgsConstructor
@Tag(
        name = "Gestión de Roles",
        description = "Operaciones de administración de roles"
)
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService roleService;


    // ============================================================
    // CREAR
    // ============================================================

    @Operation(
            summary = "Crear rol",
            description = "Crea un nuevo rol"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Rol creado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El nombre del rol ya existe"
            )
    })
    @PostMapping
    public ResponseEntity<RoleResponse> create(
            @Valid @RequestBody RoleCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        roleService.create(request)
                );
    }


    // ============================================================
    // LISTAR
    // ============================================================

    @Operation(
            summary = "Listar roles",
            description = "Obtiene todos los roles registrados"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Roles obtenidos correctamente"
    )
    @GetMapping
    public ResponseEntity<List<RoleResponse>> findAll() {

        return ResponseEntity.ok(
                roleService.findAll()
        );
    }


    // ============================================================
    // BUSCAR POR ID
    // ============================================================

    @Operation(
            summary = "Obtener rol",
            description = "Obtiene un rol por su identificador"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Rol encontrado"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Rol no encontrado"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponse> findById(
            @Parameter(
                    description = "Identificador del rol",
                    example = "1"
            )
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                roleService.findById(id)
        );
    }


    // ============================================================
    // ACTUALIZAR
    // ============================================================

    @Operation(
            summary = "Actualizar rol",
            description = "Actualiza los datos de un rol existente"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Rol actualizado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Rol no encontrado"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "El nombre del rol ya existe"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponse> update(
            @Parameter(
                    description = "Identificador del rol",
                    example = "1"
            )
            @PathVariable Long id,

            @Valid @RequestBody RoleUpdateRequest request
    ) {

        return ResponseEntity.ok(
                roleService.update(
                        id,
                        request
                )
        );
    }


    // ============================================================
    // ELIMINAR
    // ============================================================

    @Operation(
            summary = "Eliminar rol",
            description = "Elimina un rol del sistema"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Rol eliminado correctamente"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Rol no encontrado"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(
                    description = "Identificador del rol",
                    example = "1"
            )
            @PathVariable Long id
    ) {

        roleService.delete(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}