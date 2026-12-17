package ar.mirrow.auth.application.service.email;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.name}")
    private String applicationName;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendPasswordResetEmail(
            String email,
            String token
    ) {

        String resetUrl =
                frontendUrl
                        + "/auth/reset-password?token="
                        + token;

        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setFrom(fromEmail);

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