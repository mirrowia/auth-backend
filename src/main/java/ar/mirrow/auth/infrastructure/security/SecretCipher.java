package ar.mirrow.auth.infrastructure.security;

import ar.mirrow.auth.config.SupportProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Cifra y descifra secretos guardados en la base (AES-256-GCM).
 * La clave se deriva con SHA-256 de MAIL_CONFIG_KEY. Formato
 * almacenado: Base64(IV de 12 bytes + texto cifrado con tag).
 */
@Component
public class SecretCipher {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;

    private static final int TAG_BITS = 128;

    private final SecretKeySpec key;

    private final SecureRandom random = new SecureRandom();

    public SecretCipher(
            SupportProperties properties
    ) {

        String rawKey = properties.mailConfigKey();

        if (rawKey == null || rawKey.isBlank()) {
            throw new IllegalStateException("MAIL_CONFIG_KEY no está definida");
        }

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(rawKey.getBytes(StandardCharsets.UTF_8));

            this.key = new SecretKeySpec(digest, "AES");

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo inicializar el cifrado", exception);
        }
    }

    public String encrypt(
            String plainText
    ) {

        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));

            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(
                    ByteBuffer.allocate(iv.length + encrypted.length)
                            .put(iv)
                            .put(encrypted)
                            .array()
            );

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("No se pudo cifrar el secreto", exception);
        }
    }

    public String decrypt(
            String stored
    ) {

        try {
            byte[] raw = Base64.getDecoder().decode(stored);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    key,
                    new GCMParameterSpec(TAG_BITS, raw, 0, IV_LENGTH)
            );

            byte[] plain = cipher.doFinal(raw, IV_LENGTH, raw.length - IV_LENGTH);

            return new String(plain, StandardCharsets.UTF_8);

        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "No se pudo descifrar el secreto: ¿cambió MAIL_CONFIG_KEY?",
                    exception
            );
        }
    }
}
