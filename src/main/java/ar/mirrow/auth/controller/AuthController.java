package ar.mirrow.auth.controller;

import ar.mirrow.auth.application.dto.auth.*;
import ar.mirrow.auth.application.dto.passwordreset.AdminPasswordChangeRequest;
import ar.mirrow.auth.application.dto.passwordreset.PasswordResetConfirmRequest;
import ar.mirrow.auth.application.dto.passwordreset.PasswordResetRequest;
import ar.mirrow.auth.application.service.auth.AuthService;
import ar.mirrow.auth.application.service.auth.LoginResult;
import ar.mirrow.auth.application.service.auth.TokenResult;
import ar.mirrow.auth.application.service.passwordreset.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(
        name = "Autenticación",
        description = "Operaciones de autenticación y gestión de sesiones"
)
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;


    // ============================================================
    // AUTENTICACIÓN
    // ============================================================

    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica un usuario y genera un JWT y un refresh token"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Autenticación exitosa"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Usuario o contraseña inválidos"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            )
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResult result =
                authService.login(
                        request.username(),
                        request.password()
                );

        ResponseCookie accessTokenCookie =
                createAccessTokenCookie(
                        result.accessToken()
                );

        LoginResponse response =
                new LoginResponse(
                        result.applications()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        accessTokenCookie.toString()
                )
                .body(response);
    }

    // ============================================================
    // ESTADO DE SESIÓN
    // ============================================================

    @Operation(
            summary = "Consultar estado de sesión",
            description = "Indica si existe una sesión autenticada actualmente"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado de sesión obtenido correctamente"
            )
    })
    @GetMapping("/session")
    public ResponseEntity<SessionResponse> session(
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            return ResponseEntity.ok(
                    new SessionResponse(
                            false,
                            null
                    )
            );
        }

        return ResponseEntity.ok(
                new SessionResponse(
                        true,
                        authentication.getName()
                )
        );
    }


    // ============================================================
    // REFRESH TOKEN
    // ============================================================

    @Operation(
            summary = "Renovar sesión",
            description = "Genera un nuevo JWT utilizando un refresh token válido"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Token renovado correctamente"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Refresh token inválido, revocado o expirado"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            )
    })
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(name = "refreshToken", required = false)
            String refreshToken
    ) {

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(401).build();
        }

        TokenResult result =
                authService.refresh(refreshToken);

        TokenResponse response =
                new TokenResponse(
                        "Token renovado correctamente"
                );

        return ResponseEntity.ok()
                .headers(headers -> {
                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            createAccessTokenCookie(
                                    result.accessToken()
                            ).toString()
                    );

                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            createRefreshTokenCookie(
                                    result.refreshToken()
                            ).toString()
                    );
                })
                .body(response);
    }


    // ============================================================
    // SESIÓN
    // ============================================================

    @Operation(
            summary = "Cerrar sesión",
            description = "Revoca el refresh token asociado a la sesión actual"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Logout realizado correctamente"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Autenticación requerida"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(
            @CookieValue(name = "refreshToken", required = false)
            String refreshToken
    ) {

        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        ResponseCookie accessTokenCookie =
                expireAccessTokenCookie();

        ResponseCookie refreshTokenCookie =
                expireRefreshTokenCookie();

        return ResponseEntity.ok()
                .headers(headers -> {
                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            accessTokenCookie.toString()
                    );

                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            refreshTokenCookie.toString()
                    );
                })
                .body(
                        new LogoutResponse(
                                "Logout realizado correctamente"
                        )
                );
    }


    // ============================================================
    // USUARIO AUTENTICADO
    // ============================================================

    @Operation(
            summary = "Obtener usuario autenticado",
            description = "Obtiene información del usuario asociado al JWT actual"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Información obtenida correctamente"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Autenticación requerida"
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(
            Authentication authentication
    ) {

        MeResponse response =
                authService.me(
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }


    // ============================================================
    // TEST
    // ============================================================

    @Operation(
            summary = "Probar autenticación JWT",
            description = "Verifica que el JWT enviado sea válido"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "JWT válido"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "JWT inválido o ausente"
            )
    })
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/test")
    public ResponseEntity<String> test() {

        return ResponseEntity.ok(
                "Autenticación JWT funcionando"
        );
    }

    // ============================================================
    // SELECCIÓN DE APLICACIÓN
    // ============================================================

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/select-application")
    public ResponseEntity<TokenResponse> selectApplication(
            Authentication authentication,
            @Valid @RequestBody SelectApplicationRequest request
    ) {

        TokenResult result =
                authService.selectApplication(
                        authentication.getName(),
                        request.applicationCode()
                );

        TokenResponse response =
                new TokenResponse(
                        "Aplicación seleccionada correctamente"
                );

        return ResponseEntity.ok()
                .headers(headers -> {
                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            createAccessTokenCookie(
                                    result.accessToken()
                            ).toString()
                    );

                    headers.add(
                            HttpHeaders.SET_COOKIE,
                            createRefreshTokenCookie(
                                    result.refreshToken()
                            ).toString()
                    );
                })
                .body(response);
    }

    // ============================================================
    // RECUPERACIÓN DE CONTRASEÑA
    // ============================================================

    @Operation(
            summary = "Solicitar recuperación de contraseña",
            description = "Genera un token de recuperación para el usuario asociado al email"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Solicitud procesada correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos de entrada inválidos"
            )
    })
    @PostMapping("/password-reset/request")
    public ResponseEntity<TokenResponse> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request
    ) {

        passwordResetService.requestPasswordReset(
                request.email()
        );

        /*
         * La respuesta es siempre la misma, exista o no
         * el usuario. Esto evita revelar qué emails están
         * registrados en el sistema.
         */

        return ResponseEntity.ok(
                new TokenResponse(
                        "Si el email está registrado, recibirás un enlace para restablecer la contraseña"
                )
        );
    }


    @Operation(
            summary = "Restablecer contraseña",
            description = "Cambia la contraseña utilizando un token de recuperación válido"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Contraseña restablecida correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Token inválido, expirado o datos inválidos"
            )
    })
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<TokenResponse> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request
    ) {

        passwordResetService.confirmPasswordReset(
                request.token(),
                request.newPassword()
        );

        return ResponseEntity.ok(
                new TokenResponse(
                        "Contraseña restablecida correctamente"
                )
        );
    }



    @Operation(
            summary = "Cambiar contraseña de un usuario",
            description = "Permite a un SUPERADMIN establecer una nueva contraseña"
    )
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('SUPERADMIN')")
    @PatchMapping("/users/{id}/password")
    public ResponseEntity<TokenResponse> changeUserPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminPasswordChangeRequest request
    ) {
        passwordResetService.changePasswordByAdmin(
                id,
                request.newPassword()
        );

        return ResponseEntity.ok(
                new TokenResponse(
                        "Contraseña actualizada correctamente"
                )
        );
    }



    // ============================================================
    // HELPERS DE COOKIES
    // ============================================================

    private ResponseCookie createAccessTokenCookie(
            String accessToken
    ) {
        return ResponseCookie.from(
                        "accessToken",
                        accessToken
                )
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Lax")
                .maxAge(24 * 60 * 60)
                .build();
    }

    private ResponseCookie createRefreshTokenCookie(
            String refreshToken
    ) {
        return ResponseCookie.from(
                        "refreshToken",
                        refreshToken
                )
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Lax")
                .maxAge(30L * 24 * 60 * 60)
                .build();
    }

    private ResponseCookie expireAccessTokenCookie() {
        return ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Lax")
                .maxAge(0)
                .build();
    }

    private ResponseCookie expireRefreshTokenCookie() {
        return ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .sameSite("Lax")
                .maxAge(0)
                .build();
    }
}