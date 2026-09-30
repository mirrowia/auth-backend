package ar.mirrow.auth.application.service.auth;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.application.dto.auth.MeResponse;
import ar.mirrow.auth.domain.model.Application;
import ar.mirrow.auth.domain.model.RefreshToken;
import ar.mirrow.auth.domain.model.User;

import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.domain.repository.ApplicationRepository;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final ApplicationRepository applicationRepository;

    private final UserApplicationRoleRepository userApplicationRoleRepository;

    private final TokenService tokenService;


    // ============================================================
    // LOGIN
    // ============================================================

    public LoginResult login(
            String username,
            String password
    ) {

        // ========================================================
        // Buscar usuario
        // ========================================================

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Credenciales inválidas"
                                )
                        );

        // ========================================================
        // Verificar usuario habilitado
        // ========================================================

        if (!user.enabled()) {

            throw new IllegalArgumentException(
                    "Usuario deshabilitado"
            );
        }

        // ========================================================
        // Verificar contraseña
        // ========================================================

        if (!passwordEncoder.matches(
                password,
                user.password()
        )) {

            throw new BadCredentialsException(
                    "Credenciales inválidas"
            );
        }

        // ========================================================
        // Actualizar último inicio de sesión
        // ========================================================

        userRepository.updateLastLogin(
                user.id(),
                LocalDateTime.now()
        );

        // ========================================================
        // Obtener aplicaciones y roles del usuario
        // ========================================================

        List<UserApplicationRoleResponse> applications =
                userApplicationRoleRepository
                        .findDetailsByUserId(user.id())
                        .stream()
                        .map(detail ->
                                new UserApplicationRoleResponse(
                                        detail.userId(),
                                        detail.username(),
                                        detail.applicationId(),
                                        detail.applicationName(),
                                        detail.applicationCode(),
                                        detail.roleId(),
                                        detail.roleName()
                                )
                        )
                        .toList();

        // ========================================================
        // Verificar que tenga al menos una aplicación
        // ========================================================

        // ========================================================
        // Generar token multi-aplicación
        // ========================================================

        String accessToken =
                tokenService.generateAccessToken(
                        user.username(),
                        applications
                );

        // ========================================================
        // Respuesta
        // ========================================================

        return new LoginResult(
                accessToken,
                applications
        );
    }


    // ============================================================
    // REFRESH
    // ============================================================

    public TokenResult refresh(
            String refreshToken
    ) {

        RefreshToken storedToken =
                tokenService.getValidRefreshToken(
                        refreshToken
                );

        // ========================================================
        // Buscar usuario
        // ========================================================

        User user =
                userRepository
                        .findById(storedToken.userId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado"
                                )
                        );

        // ========================================================
        // Verificar usuario habilitado
        // ========================================================

        if (!user.enabled()) {

            throw new IllegalArgumentException(
                    "Usuario deshabilitado"
            );
        }

        // ========================================================
        // Obtener aplicaciones y roles actuales del usuario
        // ========================================================

        List<UserApplicationRoleResponse> applications =
                userApplicationRoleRepository
                        .findDetailsByUserId(user.id())
                        .stream()
                        .map(detail ->
                                new UserApplicationRoleResponse(
                                        detail.userId(),
                                        detail.username(),
                                        detail.applicationId(),
                                        detail.applicationName(),
                                        detail.applicationCode(),
                                        detail.roleId(),
                                        detail.roleName()
                                )
                        )
                        .toList();

        // ========================================================
        // Verificar que siga teniendo aplicaciones asignadas
        // ========================================================

        if (applications.isEmpty()) {

            throw new IllegalArgumentException(
                    "El usuario no tiene aplicaciones asignadas"
            );
        }

        // ========================================================
        // Generar nuevo JWT multi-aplicación
        // ========================================================

        String accessToken =
                tokenService.generateAccessToken(
                        user.username(),
                        applications
                );

        // ========================================================
        // Revocar refresh token anterior
        // ========================================================

        tokenService.revokeRefreshToken(
                refreshToken
        );

        // ========================================================
        // Crear nuevo refresh token
        // ========================================================

        // TEMPORAL:
        // El modelo actual de RefreshToken todavía requiere
        // applicationId. Lo mantenemos hasta migrar ese modelo.

        String newRefreshToken =
                tokenService.createRefreshToken(
                        user.id(),
                        storedToken.applicationId()
                );

        return new TokenResult(
                accessToken,
                newRefreshToken
        );
    }


    // ============================================================
    // LOGOUT
    // ============================================================

    public void logout(String refreshToken) {

        tokenService.revokeRefreshToken(
                refreshToken
        );
    }


    // ============================================================
    // ME
    // ============================================================

    public MeResponse me(
            String username
    ) {

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado"
                                )
                        );

        List<UserApplicationRoleResponse> applications =
                userApplicationRoleRepository
                        .findDetailsByUserId(user.id())
                        .stream()
                        .map(detail ->
                                new UserApplicationRoleResponse(
                                        detail.userId(),
                                        detail.username(),
                                        detail.applicationId(),
                                        detail.applicationName(),
                                        detail.applicationCode(),
                                        detail.roleId(),
                                        detail.roleName()
                                )
                        )
                        .toList();

        return new MeResponse(
                user.id(),
                user.username(),
                user.name(),
                user.lastName(),
                user.email(),
                user.enabled(),
                applications
        );
    }

    // ============================================================
    // SELECT APPLICATION
    // ============================================================

    public TokenResult selectApplication(
            String username,
            String applicationCode
    ) {

        // ========================================================
        // Buscar usuario
        // ========================================================

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado"
                                )
                        );

        // ========================================================
        // Verificar usuario habilitado
        // ========================================================

        if (!user.enabled()) {

            throw new IllegalArgumentException(
                    "Usuario deshabilitado"
            );
        }

        // ========================================================
        // Buscar aplicación
        // ========================================================

        Application application =
                applicationRepository
                        .findByCode(applicationCode)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Aplicación no encontrada"
                                )
                        );

        // ========================================================
        // Verificar aplicación habilitada
        // ========================================================

        if (!application.enabled()) {

            throw new IllegalArgumentException(
                    "Aplicación deshabilitada"
            );
        }

        // ========================================================
        // Verificar acceso del usuario a la aplicación
        // ========================================================

        List<UserApplicationRole> assignments =
                userApplicationRoleRepository
                        .findByUserIdAndApplicationId(
                                user.id(),
                                application.id()
                        );

        if (assignments.isEmpty()) {

            throw new IllegalArgumentException(
                    "El usuario no tiene acceso a la aplicación"
            );
        }

        // ========================================================
        // Generar JWT multi-aplicación
        // ========================================================

        List<UserApplicationRoleResponse> applications =
                userApplicationRoleRepository
                        .findDetailsByUserId(user.id())
                        .stream()
                        .map(detail ->
                                new UserApplicationRoleResponse(
                                        detail.userId(),
                                        detail.username(),
                                        detail.applicationId(),
                                        detail.applicationName(),
                                        detail.applicationCode(),
                                        detail.roleId(),
                                        detail.roleName()
                                )
                        )
                        .toList();

        String accessToken =
                tokenService.generateAccessToken(
                        user.username(),
                        applications
                );

        // ========================================================
        // Crear refresh token
        // ========================================================

        String refreshToken =
                tokenService.createRefreshToken(
                        user.id(),
                        application.id()
                );

        // ========================================================
        // Respuesta
        // ========================================================

        return new TokenResult(
                accessToken,
                refreshToken
        );
    }
}