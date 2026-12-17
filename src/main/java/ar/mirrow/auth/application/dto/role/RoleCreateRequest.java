package ar.mirrow.auth.application.dto.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleCreateRequest(

        @NotBlank(
                message = "El nombre es obligatorio"
        )
        @Size(
                max = 50,
                message = "El nombre no puede superar los 50 caracteres"
        )
        String name,

        @Size(
                max = 255,
                message = "La descripción no puede superar los 255 caracteres"
        )
        String description

) {}
