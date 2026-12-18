package ar.mirrow.auth.application.dto.releasenotes;

import java.time.LocalDateTime;

public record ReleaseSeenResponse(

        String applicationCode,

        String lastSeenVersion,

        LocalDateTime seenAt

) {}
