package ar.mirrow.auth.application.dto.releasenotes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ReleaseSeenRequest(

        @NotBlank(message = "La versión es obligatoria")
        @Pattern(
                regexp = "^\\d{1,4}\\.\\d{1,4}\\.\\d{1,4}$",
                message = "La versión debe tener el formato X.Y.Z"
        )
        String version

) {}
