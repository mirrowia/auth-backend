package ar.mirrow.auth.application.service.passwordreset;

import ar.mirrow.auth.application.service.email.EmailService;
import ar.mirrow.auth.domain.model.PasswordResetToken;
import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.domain.repository.PasswordResetTokenRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private static final Logger log =
            LoggerFactory.getLogger(PasswordResetService.class);

    private static final int TOKEN_EXPIRATION_MINUTES = 30;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    // ============================================================
    // SOLICITAR RECUPERACIÓN
    // ============================================================

    @Transactional
    public String requestPasswordReset(String email) {

        User user =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        /*
         * No informamos si el email existe o no.
         * Esto evita enumeración de usuarios.
         */
        if (user == null || !user.enabled()) {
            return null;
        }

        LocalDateTime now =
                LocalDateTime.now();

        // ========================================================
        // Invalidar tokens anteriores
        // ========================================================

        passwordResetTokenRepository.invalidateActiveTokens(
                user.id(),
                now
        );

        // ========================================================
        // Generar token
        // ========================================================

        String rawToken =
                generateToken();

        String tokenHash =
                hashToken(rawToken);

        LocalDateTime expiresAt =
                now.plusMinutes(TOKEN_EXPIRATION_MINUTES);

        // ========================================================
        // Crear dominio
        // ========================================================

        PasswordResetToken resetToken =
                new PasswordResetToken(
                        null,
                        user.id(),
                        tokenHash,
                        expiresAt,
                        null,
                        now
                );

        // ========================================================
        // Guardar
        // ========================================================

        passwordResetTokenRepository.save(
                resetToken
        );

        emailService.sendPasswordResetEmail(
                user.email(),
                rawToken
        );

        return null;
    }

    // ============================================================
    // CONFIRMAR RECUPERACIÓN
    // ============================================================

    @Transactional
    public void confirmPasswordReset(
            String rawToken,
            String newPassword
    ) {

        String tokenHash =
                hashToken(rawToken);

        PasswordResetToken resetToken =
                passwordResetTokenRepository
                        .findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Token de recuperación inválido"
                                )
                        );

        LocalDateTime now =
                LocalDateTime.now();

        // ========================================================
        // Verificar que no haya sido utilizado
        // ========================================================

        if (resetToken.usedAt() != null) {

            throw new IllegalArgumentException(
                    "El token de recuperación ya fue utilizado"
            );
        }

        // ========================================================
        // Verificar expiración
        // ========================================================

        if (!resetToken.expiresAt().isAfter(now)) {

            throw new IllegalArgumentException(
                    "El token de recuperación ha expirado"
            );
        }

        // ========================================================
        // Buscar usuario
        // ========================================================

        User user =
                userRepository
                        .findById(resetToken.userId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado"
                                )
                        );

        if (!user.enabled()) {

            throw new IllegalArgumentException(
                    "Usuario deshabilitado"
            );
        }

        // ========================================================
        // Actualizar contraseña
        // ========================================================

        String encodedPassword =
                passwordEncoder.encode(
                        newPassword
                );

        User updatedUser =
                new User(
                        user.id(),
                        user.name(),
                        user.lastName(),
                        user.email(),
                        user.username(),
                        encodedPassword,
                        true,
                        user.lastLogin(),
                        user.createdAt(),
                        now
                );

        userRepository.save(
                updatedUser
        );

        // ========================================================
        // Marcar token como utilizado
        // ========================================================

        passwordResetTokenRepository.markAsUsed(
                resetToken.id(),
                now
        );
    }

    // ============================================================
    // CAMBIO DE CONTRASEÑA POR SUPERADMIN
    // ============================================================

    @Transactional
    public void changePasswordByAdmin(Long userId, String newPassword) {

        User user = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado"
                        )
                );

        LocalDateTime now = LocalDateTime.now();

        String encodedPassword = passwordEncoder.encode(newPassword);

        User updatedUser = new User(
                user.id(),
                user.name(),
                user.lastName(),
                user.email(),
                user.username(),
                encodedPassword,
                user.enabled(),
                user.lastLogin(),
                user.createdAt(),
                now
        );

        userRepository.save(updatedUser);

        // Invalidar tokens de recuperación anteriores.
        passwordResetTokenRepository.invalidateActiveTokens(
                user.id(),
                now
        );

        log.info(
                "Contraseña actualizada por un administrador para el usuario ID {}",
                user.id()
        );
    }

    // ============================================================
    // GENERAR TOKEN
    // ============================================================

    private String generateToken() {

        byte[] bytes =
                new byte[32];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // ============================================================
    // HASH SHA-256
    // ============================================================

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            token.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder hex =
                    new StringBuilder();

            for (byte b : hash) {

                hex.append(
                        String.format(
                                "%02x",
                                b
                        )
                );
            }

            return hex.toString();

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 no disponible",
                    e
            );
        }
    }
}