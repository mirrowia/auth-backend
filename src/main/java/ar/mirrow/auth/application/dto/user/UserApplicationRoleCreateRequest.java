package ar.mirrow.auth.application.dto.user;

import jakarta.validation.constraints.NotNull;

public record UserApplicationRoleCreateRequest(

        @NotNull(
                message = "El usuario es obligatorio"
        )
        Long userId,

        @NotNull(
                message = "La aplicación es obligatoria"
        )
        Long applicationId,

        @NotNull(
                message = "El rol es obligatorio"
        )
        Long roleId

) {}