package ar.mirrow.auth.application.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(

        @Size(
                max = 255,
                message = "El nombre no puede superar los 255 caracteres"
        )
        String name,

        @Size(
                max = 255,
                message = "El apellido no puede superar los 255 caracteres"
        )
        String lastName,

        @Email(
                message = "El email no tiene un formato válido"
        )
        @Size(
                max = 255,
                message = "El email no puede superar los 255 caracteres"
        )
        String email,

        @Size(
                max = 255,
                message = "El usuario no puede superar los 255 caracteres"
        )
        String username,

        @Size(
                min = 8,
                max = 255,
                message = "La contraseña debe tener entre 8 y 255 caracteres"
        )
        String password,

        Boolean enabled

) {}