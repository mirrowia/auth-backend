package ar.mirrow.auth.application.service.support;

import ar.mirrow.auth.application.dto.support.SupportContextResponse;
import ar.mirrow.auth.application.dto.support.SupportReportResponse;
import ar.mirrow.auth.application.exception.support.MailConfigNotConfiguredException;
import ar.mirrow.auth.application.exception.support.SupportReportForbiddenException;
import ar.mirrow.auth.application.exception.support.SupportReportNotFoundException;
import ar.mirrow.auth.application.exception.support.SupportReportStateException;
import ar.mirrow.auth.application.exception.support.SupportReportValidationException;
import ar.mirrow.auth.domain.model.SupportAttachmentKind;
import ar.mirrow.auth.domain.model.SupportReport;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import ar.mirrow.auth.domain.model.SupportReportStatus;
import ar.mirrow.auth.domain.model.SupportReportType;
import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import ar.mirrow.auth.domain.repository.MailConfigRepository;
import ar.mirrow.auth.domain.repository.SupportReportRepository;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reportes de problema y consultas/solicitudes creados desde el portal.
 *
 * Los usuarios con rol ADMIN o SUPERADMIN en AUTH los envían en el
 * momento; los demás quedan PENDIENTES hasta que un ADMIN/SUPERADMIN
 * los apruebe (se envían) o rechace. Los logs del día se capturan al
 * crear el reporte, así se envían los del día en que ocurrió el problema.
 */
@Slf4j
@Service
public class SupportReportService {

    private static final Set<String> REVIEWER_ROLES = Set.of("ADMIN", "SUPERADMIN");

    private static final Set<String> IMAGE_TYPES =
            Set.of("image/png", "image/jpeg", "image/webp", "image/gif");

    static final int MAX_IMAGES = 5;

    static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    static final int MAX_MESSAGE_LENGTH = 10_000;

    private static final List<SupportReportStatus> REVIEW_STATUSES =
            List.of(SupportReportStatus.PENDIENTE, SupportReportStatus.ERROR_ENVIO);

    private final SupportReportRepository supportReportRepository;

    private final UserRepository userRepository;

    private final UserApplicationRoleRepository userApplicationRoleRepository;

    private final SupportLogService supportLogService;

    private final SupportMailService supportMailService;

    private final MailConfigRepository mailConfigRepository;

    private final String authApplicationCode;

    public SupportReportService(
            SupportReportRepository supportReportRepository,
            UserRepository userRepository,
            UserApplicationRoleRepository userApplicationRoleRepository,
            SupportLogService supportLogService,
            SupportMailService supportMailService,
            MailConfigRepository mailConfigRepository,
            @Value("${app.application-code}") String authApplicationCode
    ) {

        this.supportReportRepository = supportReportRepository;
        this.userRepository = userRepository;
        this.userApplicationRoleRepository = userApplicationRoleRepository;
        this.supportLogService = supportLogService;
        this.supportMailService = supportMailService;
        this.mailConfigRepository = mailConfigRepository;
        this.authApplicationCode = authApplicationCode;
    }

    // ============================================================
    // CONTEXTO
    // ============================================================

    public SupportContextResponse context(
            String username
    ) {

        User user = findUser(username);
        List<UserApplicationRoleDetail> access = accessOf(user);

        Map<String, SupportContextResponse.ApplicationOption> applications =
                new LinkedHashMap<>();

        access.forEach(detail ->
                applications.putIfAbsent(
                        detail.applicationCode(),
                        new SupportContextResponse.ApplicationOption(
                                detail.applicationCode(),
                                detail.applicationName()
                        )
                )
        );

        return new SupportContextResponse(
                isReviewer(access),
                isMailConfigured(),
                List.copyOf(applications.values())
        );
    }

    // ============================================================
    // CREACIÓN
    // ============================================================

    public SupportReportResponse create(
            String username,
            String applicationCode,
            String type,
            String message,
            List<MultipartFile> images
    ) {

        // Sin cuenta de correo no se pueden enviar: no se crean reportes
        if (!isMailConfigured()) {
            throw new MailConfigNotConfiguredException();
        }

        User user = findUser(username);
        List<UserApplicationRoleDetail> access = accessOf(user);

        UserApplicationRoleDetail application = access.stream()
                .filter(detail ->
                        detail.applicationCode().equalsIgnoreCase(applicationCode)
                )
                .findFirst()
                .orElseThrow(() ->
                        new SupportReportValidationException(
                                "No tenés acceso a la aplicación " + applicationCode
                        )
                );

        SupportReportType reportType = parseType(type);
        String text = validateMessage(message);
        List<SupportReportAttachment> attachments = new ArrayList<>(readImages(images));

        // Logs del día (solo para problemas). Si fallan, el reporte se crea igual.
        String logsError = null;

        if (reportType == SupportReportType.PROBLEMA) {

            SupportLogService.LogResult logs =
                    supportLogService.fetchToday(application.applicationCode());

            if (logs.success()) {
                attachments.add(
                        new SupportReportAttachment(
                                null,
                                null,
                                SupportAttachmentKind.LOG,
                                logs.fileName(),
                                "application/gzip",
                                logs.data().length,
                                logs.data()
                        )
                );
            } else {
                logsError = logs.error();
            }
        }

        SupportReport created = supportReportRepository.create(
                new SupportReport(
                        null,
                        user.id(),
                        null,
                        null,
                        null,
                        application.applicationId(),
                        null,
                        null,
                        reportType,
                        text,
                        SupportReportStatus.PENDIENTE,
                        logsError,
                        LocalDateTime.now(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ),
                attachments
        );

        // Reload con usuario y aplicación
        SupportReport report = findReport(created.id());

        if (isReviewer(access)) {
            report = send(report, user);
        }

        return toResponse(report);
    }

    // ============================================================
    // CONSULTAS
    // ============================================================

    public List<SupportReportResponse> findMine(
            String username
    ) {

        User user = findUser(username);

        return toResponses(supportReportRepository.findByUserId(user.id()));
    }

    public List<SupportReportResponse> findForReview(
            String username
    ) {

        requireReviewer(findUser(username));

        return toResponses(supportReportRepository.findByStatusIn(REVIEW_STATUSES));
    }

    /**
     * Contenido de un adjunto. Las imágenes las ve el autor y los
     * revisores; los logs, solo los revisores.
     */
    public SupportReportAttachment getAttachment(
            String username,
            Long reportId,
            Long attachmentId
    ) {

        User user = findUser(username);
        SupportReport report = findReport(reportId);
        boolean reviewer = isReviewer(accessOf(user));

        SupportReportAttachment attachment =
                supportReportRepository.findAttachment(reportId, attachmentId)
                        .orElseThrow(() ->
                                new SupportReportNotFoundException(reportId, attachmentId)
                        );

        boolean owner = report.userId().equals(user.id());
        boolean allowed = reviewer
                || (owner && attachment.kind() == SupportAttachmentKind.IMAGEN);

        if (!allowed) {
            throw new SupportReportForbiddenException("No podés ver este adjunto");
        }

        return attachment;
    }

    // ============================================================
    // REVISIÓN
    // ============================================================

    public SupportReportResponse approve(
            String username,
            Long reportId
    ) {

        User reviewer = findUser(username);
        requireReviewer(reviewer);

        SupportReport report = findReport(reportId);
        requireReviewable(report);

        return toResponse(send(report, reviewer));
    }

    public SupportReportResponse reject(
            String username,
            Long reportId,
            String reason
    ) {

        User reviewer = findUser(username);
        requireReviewer(reviewer);

        SupportReport report = findReport(reportId);
        requireReviewable(report);

        String trimmed = reason != null && !reason.isBlank() ? reason.trim() : null;

        SupportReport updated = supportReportRepository.updateStatus(
                withReview(
                        report,
                        SupportReportStatus.RECHAZADO,
                        reviewer.id(),
                        trimmed,
                        null,
                        null
                )
        );

        return toResponse(updated);
    }

    // ============================================================
    // ENVÍO
    // ============================================================

    /**
     * Envía el reporte por correo. Si falla, queda ERROR_ENVIO con el
     * motivo y un revisor puede reintentar aprobándolo de nuevo.
     */
    private SupportReport send(
            SupportReport report,
            User sender
    ) {

        List<SupportReportAttachment> attachments =
                supportReportRepository.findAttachmentsWithData(report.id());

        String approvedBy = sender.id().equals(report.userId())
                ? null
                : sender.username();

        try {
            supportMailService.send(report, attachments, approvedBy);

            return supportReportRepository.updateStatus(
                    withReview(
                            report,
                            SupportReportStatus.ENVIADO,
                            sender.id(),
                            null,
                            LocalDateTime.now(),
                            null
                    )
            );

        } catch (Exception exception) {

            log.error("No se pudo enviar el reporte #{}", report.id(), exception);

            String error = exception.getMessage() != null
                    ? exception.getMessage()
                    : exception.getClass().getSimpleName();

            return supportReportRepository.updateStatus(
                    withReview(
                            report,
                            SupportReportStatus.ERROR_ENVIO,
                            sender.id(),
                            null,
                            null,
                            error.length() > 1000 ? error.substring(0, 1000) : error
                    )
            );
        }
    }

    // ============================================================
    // VALIDACIONES
    // ============================================================

    private SupportReportType parseType(
            String type
    ) {

        try {
            return SupportReportType.valueOf(
                    type == null ? "" : type.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            throw new SupportReportValidationException(
                    "Tipo de reporte inválido: " + type
            );
        }
    }

    private String validateMessage(
            String message
    ) {

        if (message == null || message.isBlank()) {
            throw new SupportReportValidationException("El mensaje es obligatorio");
        }

        String trimmed = message.trim();

        if (trimmed.length() > MAX_MESSAGE_LENGTH) {
            throw new SupportReportValidationException(
                    "El mensaje no puede superar los " + MAX_MESSAGE_LENGTH + " caracteres"
            );
        }

        return trimmed;
    }

    private List<SupportReportAttachment> readImages(
            List<MultipartFile> images
    ) {

        List<MultipartFile> files = images == null
                ? List.of()
                : images.stream().filter(file -> file != null && !file.isEmpty()).toList();

        if (files.size() > MAX_IMAGES) {
            throw new SupportReportValidationException(
                    "Se pueden adjuntar hasta " + MAX_IMAGES + " imágenes"
            );
        }

        List<SupportReportAttachment> result = new ArrayList<>();
        int index = 1;

        for (MultipartFile file : files) {

            String contentType = file.getContentType() != null
                    ? file.getContentType().toLowerCase(Locale.ROOT)
                    : "";

            if (!IMAGE_TYPES.contains(contentType)) {
                throw new SupportReportValidationException(
                        "Formato de imagen no permitido: " + file.getOriginalFilename()
                                + " (PNG, JPG, WEBP o GIF)"
                );
            }

            if (file.getSize() > MAX_IMAGE_BYTES) {
                throw new SupportReportValidationException(
                        "La imagen " + file.getOriginalFilename() + " supera los 5 MB"
                );
            }

            try {
                result.add(
                        new SupportReportAttachment(
                                null,
                                null,
                                SupportAttachmentKind.IMAGEN,
                                fileName(file, index++, contentType),
                                contentType,
                                file.getSize(),
                                file.getBytes()
                        )
                );
            } catch (IOException exception) {
                throw new SupportReportValidationException(
                        "No se pudo leer la imagen " + file.getOriginalFilename()
                );
            }
        }

        return result;
    }

    private String fileName(
            MultipartFile file,
            int index,
            String contentType
    ) {

        String original = file.getOriginalFilename();

        if (original != null && !original.isBlank()) {
            // Sin rutas ni caracteres problemáticos para el adjunto del correo
            String clean = original.replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_").trim();

            if (!clean.isEmpty()) {
                return clean.length() > 200 ? clean.substring(clean.length() - 200) : clean;
            }
        }

        String extension = switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            default -> "png";
        };

        return "imagen-" + index + "." + extension;
    }

    private void requireReviewable(
            SupportReport report
    ) {

        if (!REVIEW_STATUSES.contains(report.status())) {
            throw new SupportReportStateException(
                    "El reporte #" + report.id() + " ya fue " + report.status().name().toLowerCase(Locale.ROOT)
            );
        }
    }

    private void requireReviewer(
            User user
    ) {

        if (!isReviewer(accessOf(user))) {
            throw new SupportReportForbiddenException(
                    "Solo un ADMIN o SUPERADMIN de AUTH puede revisar reportes"
            );
        }
    }

    private boolean isMailConfigured() {

        return mailConfigRepository.find().isPresent();
    }

    private boolean isReviewer(
            List<UserApplicationRoleDetail> access
    ) {

        return access.stream().anyMatch(detail ->
                authApplicationCode.equalsIgnoreCase(detail.applicationCode())
                        && REVIEWER_ROLES.contains(detail.roleName())
        );
    }

    // ============================================================
    // AUXILIARES
    // ============================================================

    private List<UserApplicationRoleDetail> accessOf(
            User user
    ) {

        return userApplicationRoleRepository.findDetailsByUserId(user.id());
    }

    private User findUser(
            String username
    ) {

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado")
                );
    }

    private SupportReport findReport(
            Long id
    ) {

        return supportReportRepository.findById(id)
                .orElseThrow(() -> new SupportReportNotFoundException(id));
    }

    private SupportReport withReview(
            SupportReport report,
            SupportReportStatus status,
            Long reviewedById,
            String rejectionReason,
            LocalDateTime sentAt,
            String sendError
    ) {

        return new SupportReport(
                report.id(),
                report.userId(),
                report.username(),
                report.userFullName(),
                report.userEmail(),
                report.applicationId(),
                report.applicationCode(),
                report.applicationName(),
                report.type(),
                report.message(),
                status,
                report.logsError(),
                report.createdAt(),
                reviewedById,
                null,
                LocalDateTime.now(),
                rejectionReason,
                sentAt,
                sendError
        );
    }

    private List<SupportReportResponse> toResponses(
            List<SupportReport> reports
    ) {

        Map<Long, List<SupportReportAttachment>> attachments =
                supportReportRepository
                        .findAttachmentsMetadata(
                                reports.stream().map(SupportReport::id).toList()
                        )
                        .stream()
                        .collect(Collectors.groupingBy(SupportReportAttachment::reportId));

        return reports.stream()
                .map(report ->
                        toResponse(report, attachments.getOrDefault(report.id(), List.of()))
                )
                .toList();
    }

    private SupportReportResponse toResponse(
            SupportReport report
    ) {

        return toResponses(List.of(report)).getFirst();
    }

    private SupportReportResponse toResponse(
            SupportReport report,
            List<SupportReportAttachment> attachments
    ) {

        return new SupportReportResponse(
                report.id(),
                report.applicationCode(),
                report.applicationName(),
                report.type().name(),
                report.message(),
                report.status().name(),
                report.createdAt(),
                report.username(),
                report.userFullName(),
                report.reviewedByUsername(),
                report.reviewedAt(),
                report.rejectionReason(),
                report.sentAt(),
                report.sendError(),
                report.logsError(),
                attachments.stream()
                        .map(attachment -> new SupportReportResponse.Attachment(
                                attachment.id(),
                                attachment.kind().name(),
                                attachment.fileName(),
                                attachment.contentType(),
                                attachment.sizeBytes()
                        ))
                        .toList()
        );
    }
}
