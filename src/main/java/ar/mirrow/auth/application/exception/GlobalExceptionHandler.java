package ar.mirrow.auth.application.exception;

import ar.mirrow.auth.application.exception.application.ApplicationCodeAlreadyExistsException;
import ar.mirrow.auth.application.exception.application.ApplicationNotFoundException;
import ar.mirrow.auth.application.exception.auth.InvalidRefreshTokenException;
import ar.mirrow.auth.application.exception.auth.UsuarioDeshabilitadoException;
import ar.mirrow.auth.application.exception.role.RoleNameAlreadyExistsException;
import ar.mirrow.auth.application.exception.role.RoleNotFoundException;
import ar.mirrow.auth.application.exception.support.*;
import ar.mirrow.auth.application.exception.user.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ============================================================
    // EXCEPCIONES DE USUARIOS
    // ============================================================

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(
            UserNotFoundException exception
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUsernameAlreadyExists(
            UsernameAlreadyExistsException exception
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleEmailAlreadyExists(
            EmailAlreadyExistsException exception
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }


    // ============================================================
    // EXCEPCIONES DE APLICACIONES
    // ============================================================

    @ExceptionHandler(ApplicationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleApplicationNotFound(
            ApplicationNotFoundException exception
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(ApplicationCodeAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleApplicationCodeAlreadyExists(
            ApplicationCodeAlreadyExistsException exception
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // ============================================================
    // EXCEPCIONES DE ROLES
    // ============================================================

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleRoleNotFound(
            RoleNotFoundException exception
    ) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(RoleNameAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleRoleNameAlreadyExists(
            RoleNameAlreadyExistsException exception
    ) {

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // ============================================================
    // EXCEPCIONES DE ASIGNACIÓN DE ROLES
    // ============================================================

    @ExceptionHandler(
            UserApplicationRoleNotFoundException.class
    )
    public ResponseEntity<Map<String, Object>>
    handleUserApplicationRoleNotFound(
            UserApplicationRoleNotFoundException exception
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
    }

    @ExceptionHandler(
            UserApplicationRoleAlreadyExistsException.class
    )
    public ResponseEntity<Map<String, Object>>
    handleUserApplicationRoleAlreadyExists(
            UserApplicationRoleAlreadyExistsException exception
    ) {
        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // ============================================================
    // AUTENTICACIÓN
    // ============================================================

    @ExceptionHandler(
            InvalidRefreshTokenException.class
    )
    public ResponseEntity<Map<String, Object>>
    handleInvalidRefreshToken(
            InvalidRefreshTokenException exception
    ) {

        return buildResponse(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
    }

    // ============================================================
    // VALIDACIONES
    // ============================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException exception
    ) {

        Map<String, String> errors =
                new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", "Error de validación");
        body.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }


    // ============================================================
    // RESPUESTA COMÚN
    // ============================================================

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status,
            String message
    ) {

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put(
                "timestamp",
                LocalDateTime.now()
        );

        body.put(
                "status",
                status.value()
        );

        body.put(
                "error",
                status.getReasonPhrase()
        );

        body.put(
                "message",
                message
        );

        return ResponseEntity
                .status(status)
                .body(body);
    }

    // ============================================================
    // USUARIO DESHABILITADO
    // ============================================================

    @ExceptionHandler(UsuarioDeshabilitadoException.class)
    public ResponseEntity<Map<String, Object>> handleUsuarioDeshabilitado(
            UsuarioDeshabilitadoException exception
    ) {
        return buildResponse(
                HttpStatus.FORBIDDEN,
                exception.getMessage()
        );
    }

    // ============================================================
    // REPORTES
    // ============================================================

    @ExceptionHandler(SupportReportNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleSupportReportNotFound(
            SupportReportNotFoundException exception
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SupportReportValidationException.class)
    public ResponseEntity<Map<String, Object>> handleSupportReportValidation(
            SupportReportValidationException exception
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(SupportReportForbiddenException.class)
    public ResponseEntity<Map<String, Object>> handleSupportReportForbidden(
            SupportReportForbiddenException exception
    ) {
        return buildResponse(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler(SupportReportStateException.class)
    public ResponseEntity<Map<String, Object>> handleSupportReportState(
            SupportReportStateException exception
    ) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MailConfigValidationException.class)
    public ResponseEntity<Map<String, Object>> handleMailConfigValidation(
            MailConfigValidationException exception
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MailConfigNotConfiguredException.class)
    public ResponseEntity<Map<String, Object>> handleMailConfigNotConfigured(
            MailConfigNotConfiguredException exception
    ) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MailConfigTestException.class)
    public ResponseEntity<Map<String, Object>> handleMailConfigTest(
            MailConfigTestException exception
    ) {
        return buildResponse(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSize(
            MaxUploadSizeExceededException exception
    ) {
        return buildResponse(
                HttpStatus.CONTENT_TOO_LARGE,
                "Los adjuntos superan el tamaño permitido (5 MB por imagen)"
        );
    }
}
