package ar.mirrow.auth.application.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record SelectApplicationRequest(

        @NotBlank(message = "La aplicación es obligatoria")
        String applicationCode

) {
}