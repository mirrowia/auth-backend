package ar.mirrow.auth.application.dto.support;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MailConfigRequest(
        @NotBlank(message = "El host es obligatorio")
        String host,

        @NotNull(message = "El puerto es obligatorio")
        @Min(value = 1, message = "Puerto inválido")
        @Max(value = 65535, message = "Puerto inválido")
        Integer port,

        @NotBlank(message = "El usuario es obligatorio")
        String username,

        /** Vacía al modificar: se conserva la contraseña guardada. */
        String password
) {
}
