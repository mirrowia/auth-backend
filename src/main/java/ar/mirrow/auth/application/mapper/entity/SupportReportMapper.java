package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.SupportReport;
import ar.mirrow.auth.domain.model.SupportReportAttachment;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportAttachmentEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.SupportReportEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.UserEntity;
import ar.mirrow.auth.infrastructure.persistence.repository.SupportReportAttachmentJpaRepository.AttachmentMetadata;
import org.springframework.stereotype.Component;

@Component
public class SupportReportMapper {

    public SupportReport toDomain(
            SupportReportEntity entity
    ) {

        if (entity == null) {
            return null;
        }

        UserEntity user = entity.getUser();
        UserEntity reviewer = entity.getReviewedBy();

        return new SupportReport(
                entity.getId(),
                user.getId(),
                user.getUsername(),
                fullName(user),
                user.getEmail(),
                entity.getApplication().getId(),
                entity.getApplication().getCode(),
                entity.getApplication().getName(),
                entity.getType(),
                entity.getMessage(),
                entity.getStatus(),
                entity.getLogsError(),
                entity.getCreatedAt(),
                reviewer != null ? reviewer.getId() : null,
                reviewer != null ? reviewer.getUsername() : null,
                entity.getReviewedAt(),
                entity.getRejectionReason(),
                entity.getSentAt(),
                entity.getSendError()
        );
    }

    public SupportReportAttachment toDomain(
            SupportReportAttachmentEntity entity
    ) {

        return new SupportReportAttachment(
                entity.getId(),
                entity.getReportId(),
                entity.getKind(),
                entity.getFileName(),
                entity.getContentType(),
                entity.getSizeBytes(),
                entity.getData()
        );
    }

    public SupportReportAttachment toDomain(
            AttachmentMetadata metadata
    ) {

        return new SupportReportAttachment(
                metadata.getId(),
                metadata.getReportId(),
                metadata.getKind(),
                metadata.getFileName(),
                metadata.getContentType(),
                metadata.getSizeBytes(),
                null
        );
    }

    private String fullName(
            UserEntity user
    ) {

        String name = user.getName() != null ? user.getName().trim() : "";
        String lastName = user.getLastName() != null ? user.getLastName().trim() : "";
        String full = (name + " " + lastName).trim();

        return full.isEmpty() ? user.getUsername() : full;
    }
}
