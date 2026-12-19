package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.SupportReportMapper;
import ar.mirrow.auth.domain.model.SupportReport;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import ar.mirrow.auth.domain.model.SupportReportStatus;
import ar.mirrow.auth.domain.repository.SupportReportRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportAttachmentEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SupportReportRepositoryImpl
        implements SupportReportRepository {

    private final SupportReportJpaRepository jpaRepository;

    private final SupportReportAttachmentJpaRepository attachmentJpaRepository;

    private final UserJpaRepository userJpaRepository;

    private final ApplicationJpaRepository applicationJpaRepository;

    private final SupportReportMapper mapper;

    @Override
    @Transactional
    public SupportReport create(
            SupportReport report,
            List<SupportReportAttachment> attachments
    ) {

        SupportReportEntity entity = new SupportReportEntity();

        entity.setUser(
                userJpaRepository.findById(report.userId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Usuario no encontrado: " + report.userId()
                                )
                        )
        );
        entity.setApplication(
                applicationJpaRepository.findById(report.applicationId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Aplicación no encontrada: " + report.applicationId()
                                )
                        )
        );
        entity.setType(report.type());
        entity.setMessage(report.message());
        entity.setStatus(report.status());
        entity.setLogsError(report.logsError());
        entity.setCreatedAt(report.createdAt());

        SupportReportEntity saved = jpaRepository.save(entity);

        for (SupportReportAttachment attachment : attachments) {

            SupportReportAttachmentEntity attachmentEntity =
                    new SupportReportAttachmentEntity();

            attachmentEntity.setReportId(saved.getId());
            attachmentEntity.setKind(attachment.kind());
            attachmentEntity.setFileName(attachment.fileName());
            attachmentEntity.setContentType(attachment.contentType());
            attachmentEntity.setSizeBytes(attachment.sizeBytes());
            attachmentEntity.setData(attachment.data());

            attachmentJpaRepository.save(attachmentEntity);
        }

        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public SupportReport updateStatus(
            SupportReport report
    ) {

        SupportReportEntity entity =
                jpaRepository.findDetailedById(report.id())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Reporte no encontrado: " + report.id()
                                )
                        );

        entity.setStatus(report.status());
        entity.setReviewedBy(
                report.reviewedById() != null
                        ? userJpaRepository.findById(report.reviewedById()).orElse(null)
                        : null
        );
        entity.setReviewedAt(report.reviewedAt());
        entity.setRejectionReason(report.rejectionReason());
        entity.setSentAt(report.sentAt());
        entity.setSendError(report.sendError());

        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SupportReport> findById(
            Long id
    ) {

        return jpaRepository.findDetailedById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportReport> findByUserId(
            Long userId
    ) {

        return jpaRepository.findAllByUserId(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportReport> findByStatusIn(
            Collection<SupportReportStatus> statuses
    ) {

        return jpaRepository.findAllByStatusIn(statuses)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportReportAttachment> findAttachmentsMetadata(
            Collection<Long> reportIds
    ) {

        if (reportIds.isEmpty()) {
            return List.of();
        }

        return attachmentJpaRepository.findMetadataByReportIdIn(reportIds)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportReportAttachment> findAttachmentsWithData(
            Long reportId
    ) {

        return attachmentJpaRepository.findAllByReportIdOrderByIdAsc(reportId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SupportReportAttachment> findAttachment(
            Long reportId,
            Long attachmentId
    ) {

        return attachmentJpaRepository.findByIdAndReportId(attachmentId, reportId)
                .map(mapper::toDomain);
    }
}
