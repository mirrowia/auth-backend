package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.support.SupportContextResponse;
import ar.mirrow.auth.application.dto.support.SupportReportRejectRequest;
import ar.mirrow.auth.application.dto.support.SupportReportResponse;
import ar.mirrow.auth.application.service.support.SupportReportService;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/support-reports")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Reportes",
        description = "Reportes de problema y consultas/solicitudes enviados desde el portal"
)
public class SupportReportController {

    private final SupportReportService supportReportService;

    @Operation(
            summary = "Contexto para crear reportes",
            description = "Aplicaciones asignadas al usuario y si es revisor (ADMIN/SUPERADMIN en AUTH)"
    )
    @GetMapping("/context")
    public ResponseEntity<SupportContextResponse> context(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                supportReportService.context(authentication.getName())
        );
    }

    @Operation(
            summary = "Crear reporte",
            description = "Crea un reporte. Si el usuario es revisor se envía en el momento; si no, queda pendiente de aprobación"
    )
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SupportReportResponse> create(
            Authentication authentication,
            @RequestParam String applicationCode,
            @RequestParam String type,
            @RequestParam String message,
            @RequestParam(name = "images", required = false) List<MultipartFile> images
    ) {

        return ResponseEntity.ok(
                supportReportService.create(
                        authentication.getName(),
                        applicationCode,
                        type,
                        message,
                        images
                )
        );
    }

    @Operation(summary = "Mis reportes")
    @GetMapping("/mine")
    public ResponseEntity<List<SupportReportResponse>> findMine(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                supportReportService.findMine(authentication.getName())
        );
    }

    @Operation(
            summary = "Reportes a revisar",
            description = "Pendientes de aprobación y con error de envío (solo ADMIN/SUPERADMIN de AUTH)"
    )
    @GetMapping("/review")
    public ResponseEntity<List<SupportReportResponse>> findForReview(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                supportReportService.findForReview(authentication.getName())
        );
    }

    @Operation(summary = "Descargar un adjunto")
    @GetMapping("/{id}/attachments/{attachmentId}")
    public ResponseEntity<byte[]> attachment(
            Authentication authentication,
            @PathVariable Long id,
            @PathVariable Long attachmentId
    ) {

        SupportReportAttachment attachment =
                supportReportService.getAttachment(
                        authentication.getName(),
                        id,
                        attachmentId
                );

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(attachment.fileName(), StandardCharsets.UTF_8)
                                .build()
                                .toString()
                )
                .header("X-Content-Type-Options", "nosniff")
                .body(attachment.data());
    }

    @Operation(summary = "Aprobar y enviar un reporte")
    @PostMapping("/{id}/approve")
    public ResponseEntity<SupportReportResponse> approve(
            Authentication authentication,
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                supportReportService.approve(authentication.getName(), id)
        );
    }

    @Operation(summary = "Rechazar un reporte")
    @PostMapping("/{id}/reject")
    public ResponseEntity<SupportReportResponse> reject(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody(required = false) SupportReportRejectRequest request
    ) {

        return ResponseEntity.ok(
                supportReportService.reject(
                        authentication.getName(),
                        id,
                        request != null ? request.reason() : null
                )
        );
    }
}
