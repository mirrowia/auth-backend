package ar.mirrow.auth.application.service.support;

import ar.mirrow.auth.config.SupportProperties;
import ar.mirrow.auth.domain.model.SupportAttachmentKind;
import ar.mirrow.auth.domain.model.SupportReport;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import ar.mirrow.auth.domain.model.SupportReportType;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Envía un reporte por correo a SUPPORT_REPORT_EMAIL con sus adjuntos,
 * usando la cuenta configurada en mail_config.
 */
@Service
@RequiredArgsConstructor
public class SupportMailService {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MailConfigService mailConfigService;

    private final SupportProperties properties;

    public void send(
            SupportReport report,
            List<SupportReportAttachment> attachments,
            String approvedBy
    ) throws MessagingException {

        JavaMailSenderImpl sender = mailConfigService.buildSender();

        MimeMessage message = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(sender.getUsername());
        helper.setTo(properties.reportEmail());

        if (report.userEmail() != null && !report.userEmail().isBlank()) {
            helper.setReplyTo(report.userEmail());
        }

        helper.setSubject(
                "[" + typeLabel(report.type()) + "] "
                        + report.applicationName()
                        + " - #" + report.id()
        );

        helper.setText(body(report, attachments, approvedBy), false);

        for (SupportReportAttachment attachment : attachments) {
            helper.addAttachment(
                    attachment.fileName(),
                    new ByteArrayResource(attachment.data()),
                    attachment.contentType()
            );
        }

        sender.send(message);
    }

    private String body(
            SupportReport report,
            List<SupportReportAttachment> attachments,
            String approvedBy
    ) {

        StringBuilder text = new StringBuilder();

        text.append("Tipo: ").append(typeLabel(report.type())).append('\n');
        text.append("Aplicación: ").append(report.applicationName())
                .append(" (").append(report.applicationCode()).append(")\n");
        text.append("Usuario: ").append(report.userFullName())
                .append(" (").append(report.username()).append(")\n");

        if (report.userEmail() != null && !report.userEmail().isBlank()) {
            text.append("Correo: ").append(report.userEmail()).append('\n');
        }

        text.append("Fecha: ").append(report.createdAt().format(DATE_TIME)).append('\n');

        if (approvedBy != null) {
            text.append("Aprobado por: ").append(approvedBy).append('\n');
        }

        text.append("Reporte: #").append(report.id()).append("\n\n");
        text.append("Mensaje:\n").append(report.message()).append("\n");

        if (report.type() == SupportReportType.PROBLEMA) {
            text.append('\n');
            text.append(
                    report.logsError() == null
                            ? "Se adjuntan los logs del día de la aplicación."
                            : "No se adjuntaron logs. " + report.logsError()
            );
            text.append('\n');
        }

        long images = attachments.stream()
                .filter(attachment -> attachment.kind() == SupportAttachmentKind.IMAGEN)
                .count();

        if (images > 0) {
            text.append("Imágenes adjuntas: ").append(images).append('\n');
        }

        return text.toString();
    }

    private String typeLabel(
            SupportReportType type
    ) {

        return type == SupportReportType.PROBLEMA
                ? "Reporte de problema"
                : "Consulta o solicitud";
    }
}
