package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.user.UserApplicationAccessRequest;
import ar.mirrow.auth.application.service.user.UserApplicationAccessService;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAuthority('APP_AUTH') and hasRole('SUPERADMIN')")
@Tag(
        name = "Accesos de usuarios",
        description = "Gestión de aplicaciones y roles asignados a usuarios"
)
public class UserApplicationAccessController {

    private final UserApplicationAccessService accessService;

    @Operation(
            summary = "Obtener accesos del usuario",
            description = "Obtiene las aplicaciones y roles asignados a un usuario"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Accesos obtenidos correctamente"
    )
    @GetMapping("/api/users/{userId}/applications")
    public ResponseEntity<List<UserApplicationRoleDetail>> findByUser(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                accessService.findByUserId(userId)
        );
    }

    @Operation(
            summary = "Actualizar accesos del usuario",
            description = "Reemplaza las aplicaciones y roles asignados al usuario"
    )
    @ApiResponse(
            responseCode = "204",
            description = "Accesos actualizados correctamente"
    )
    @PutMapping("/api/users/{userId}/applications")
    public ResponseEntity<Void> update(
            @PathVariable Long userId,
            @RequestBody List<@Valid UserApplicationAccessRequest> requests
    ) {

        accessService.update(userId, requests);

        return ResponseEntity.noContent().build();
    }
}