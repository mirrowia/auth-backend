package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.support.MailConfigRequest;
import ar.mirrow.auth.application.dto.support.MailConfigResponse;
import ar.mirrow.auth.application.dto.support.MailConfigTestResponse;
import ar.mirrow.auth.application.service.support.MailConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mail-config")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('APP_AUTH') and hasRole('SUPERADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(
        name = "Cuenta de correo",
        description = "Cuenta SMTP que envía los reportes del portal y la recuperación de contraseña"
)
public class MailConfigController {

    private final MailConfigService mailConfigService;

    @Operation(summary = "Ver la configuración (sin contraseña)")
    @GetMapping
    public ResponseEntity<MailConfigResponse> get() {

        return ResponseEntity.ok(mailConfigService.get());
    }

    @Operation(
            summary = "Guardar la configuración",
            description = "Crea o reemplaza la cuenta SMTP. La contraseña se guarda cifrada; vacía, se conserva la actual"
    )
    @PutMapping
    public ResponseEntity<MailConfigResponse> save(
            @Valid @RequestBody MailConfigRequest request
    ) {

        return ResponseEntity.ok(mailConfigService.save(request));
    }

    @Operation(
            summary = "Enviar un correo de prueba",
            description = "Envía un correo al destinatario de los reportes con la cuenta guardada"
    )
    @PostMapping("/test")
    public ResponseEntity<MailConfigTestResponse> test(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                new MailConfigTestResponse(
                        mailConfigService.sendTest(authentication.getName())
                )
        );
    }
}
