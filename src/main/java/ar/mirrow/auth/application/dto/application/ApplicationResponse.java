package ar.mirrow.auth.application.dto.application;

import java.time.LocalDateTime;

public record ApplicationResponse(

        Long id,

        String name,

        String code,

        String description,

        boolean enabled,

        LocalDateTime createdAt

) {}