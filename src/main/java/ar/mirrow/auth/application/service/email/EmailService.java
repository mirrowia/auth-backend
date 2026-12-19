package ar.mirrow.auth.application.service.email;

import ar.mirrow.auth.application.service.support.MailConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;

/**
 * Correo de recuperación de contraseña. Usa la misma cuenta SMTP que
 * los reportes del portal (tabla mail_config).
 */
@Service
@RequiredArgsConstructor
public class EmailService {

    private final MailConfigService mailConfigService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.name}")
    private String applicationName;

    public void sendPasswordResetEmail(
            String email,
            String token
    ) {

        String resetUrl =
                frontendUrl
                        + "/auth/reset-password?token="
                        + token;

        JavaMailSenderImpl mailSender =
                mailConfigService.buildSender();

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(mailSender.getUsername());

        message.setTo(email);

        message.setSubject(
                "Recuperación de contraseña - " + applicationName
        );

        message.setText(
                """
                Hola,

                Recibimos una solicitud para restablecer tu contraseña.

                Para establecer una nueva contraseña, ingresá al siguiente enlace:

                %s

                Este enlace es válido durante 30 minutos y solamente puede utilizarse una vez.

                Si no solicitaste este cambio, podés ignorar este correo.

                Saludos.
                """.formatted(resetUrl)
        );

        mailSender.send(message);
    }
}