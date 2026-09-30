package ar.mirrow.auth.application.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 255, message = "El nombre no puede superar los 255 caracteres")
        String name,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 255, message = "El apellido no puede superar los 255 caracteres")
        String lastName,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no tiene un formato válido")
        @Size(max = 255, message = "El email no puede superar los 255 caracteres")
        String email,

        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 255, message = "El usuario no puede superar los 255 caracteres")
        String username,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(
                min = 8,
                max = 255,
                message = "La contraseña debe tener entre 8 y 255 caracteres"
        )
        String password
) {}