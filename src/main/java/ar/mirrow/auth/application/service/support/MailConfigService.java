package ar.mirrow.auth.application.service.support;

import ar.mirrow.auth.application.dto.support.MailConfigRequest;
import ar.mirrow.auth.application.dto.support.MailConfigResponse;
import ar.mirrow.auth.application.exception.support.MailConfigNotConfiguredException;
import ar.mirrow.auth.application.exception.support.MailConfigTestException;
import ar.mirrow.auth.application.exception.support.MailConfigValidationException;
import ar.mirrow.auth.config.SupportProperties;
import ar.mirrow.auth.domain.model.MailConfig;
import ar.mirrow.auth.domain.repository.MailConfigRepository;
import ar.mirrow.auth.infrastructure.security.SecretCipher;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Properties;

/**
 * Cuenta SMTP que envía todos los correos (reportes del portal y
 * recuperación de contraseña), guardada en la tabla mail_config.
 * Puerto 465: SSL directo (como spring.mail). Cualquier otro puerto
 * (p. ej. 587): STARTTLS obligatorio.
 */
@Service
@RequiredArgsConstructor
public class MailConfigService {

    private static final int SSL_PORT = 465;

    private final MailConfigRepository mailConfigRepository;

    private final SecretCipher secretCipher;

    private final SupportProperties supportProperties;

    public MailConfigResponse get() {

        return mailConfigRepository.find()
                .map(config -> new MailConfigResponse(
                        true,
                        config.host(),
                        config.port(),
                        config.username(),
                        config.updatedAt()
                ))
                .orElseGet(() -> new MailConfigResponse(false, null, null, null, null));
    }

    /**
     * Crea o reemplaza la configuración. Si la contraseña viene vacía
     * y ya hay una cuenta configurada, se conserva la guardada.
     */
    public MailConfigResponse save(
            MailConfigRequest request
    ) {

        String encryptedPassword;

        if (request.password() != null && !request.password().isBlank()) {
            encryptedPassword = secretCipher.encrypt(request.password());
        } else {
            encryptedPassword = mailConfigRepository.find()
                    .map(MailConfig::encryptedPassword)
                    .orElseThrow(() ->
                            new MailConfigValidationException(
                                    "La contraseña es obligatoria al configurar la cuenta por primera vez"
                            )
                    );
        }

        mailConfigRepository.save(
                new MailConfig(
                        request.host().trim(),
                        request.port(),
                        request.username().trim(),
                        encryptedPassword,
                        LocalDateTime.now()
                )
        );

        return get();
    }

    /**
     * Envía un correo de prueba a SUPPORT_REPORT_EMAIL con la cuenta guardada.
     *
     * @return la dirección a la que se envió
     */
    public String sendTest(
            String requestedBy
    ) {

        JavaMailSenderImpl sender = buildSender();

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender.getUsername());
        message.setTo(supportProperties.reportEmail());
        message.setSubject("Prueba de la cuenta de correo");
        message.setText(
                """
                Este es un correo de prueba enviado desde la configuración de correo del portal.

                Si lo recibiste, la cuenta que envía los reportes y la recuperación de contraseña está bien configurada.

                Solicitado por: %s
                """.formatted(requestedBy)
        );

        try {
            sender.send(message);
        } catch (Exception exception) {
            throw new MailConfigTestException(
                    exception.getMessage() != null
                            ? exception.getMessage()
                            : exception.getClass().getSimpleName()
            );
        }

        return supportProperties.reportEmail();
    }

    /**
     * Arma un JavaMailSender con la configuración guardada.
     */
    public JavaMailSenderImpl buildSender() {

        MailConfig config = mailConfigRepository.find()
                .orElseThrow(MailConfigNotConfiguredException::new);

        JavaMailSenderImpl sender = new JavaMailSenderImpl();

        sender.setHost(config.host());
        sender.setPort(config.port());
        sender.setUsername(config.username());
        sender.setPassword(secretCipher.decrypt(config.encryptedPassword()));
        sender.setDefaultEncoding("UTF-8");

        Properties properties = sender.getJavaMailProperties();

        properties.put("mail.debug", "false");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.ssl.trust", config.host());
        properties.put("mail.smtp.connectiontimeout", "5000");
        properties.put("mail.smtp.timeout", "5000");
        properties.put("mail.smtp.writetimeout", "5000");

        if (config.port() == SSL_PORT) {
            // 465: SSL directo (igual que spring.mail)
            properties.put("mail.smtp.ssl.enable", "true");
            properties.put("mail.smtp.socketFactory.port", String.valueOf(config.port()));
            properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            properties.put("mail.smtp.socketFactory.fallback", "false");
        } else {
            // 587 y otros: conexión inicial sin cifrar que pasa a TLS con STARTTLS.
            // Es obligatorio: si el servidor no lo ofrece, no se envía en texto plano.
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.starttls.required", "true");
        }

        return sender;
    }
}
