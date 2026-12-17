package ar.mirrow.auth.application.dto.application;

import jakarta.validation.constraints.Size;

public record ApplicationUpdateRequest(

        @Size(
                max = 100,
                message = "El nombre no puede superar los 100 caracteres"
        )
        String name,

        @Size(
                max = 50,
                message = "El código no puede superar los 50 caracteres"
        )
        String code,

        @Size(
                max = 255,
                message = "La descripción no puede superar los 255 caracteres"
        )
        String description,

        Boolean enabled

) {}