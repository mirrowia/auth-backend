package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.PasswordResetToken;
import ar.mirrow.auth.infrastructure.persistence.entity.PasswordResetTokenEntity;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetTokenMapper {

    public PasswordResetToken toDomain(PasswordResetTokenEntity entity) {

        if (entity == null) {
            return null;
        }

        return new PasswordResetToken(
                entity.getId(),
                entity.getUser().getId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getUsedAt(),
                entity.getCreatedAt()
        );
    }

    public PasswordResetTokenEntity toEntity(
            PasswordResetToken domain
    ) {

        if (domain == null) {
            return null;
        }

        PasswordResetTokenEntity entity =
                new PasswordResetTokenEntity();

        entity.setId(domain.id());
        entity.setTokenHash(domain.tokenHash());
        entity.setExpiresAt(domain.expiresAt());
        entity.setUsedAt(domain.usedAt());
        entity.setCreatedAt(domain.createdAt());

        return entity;
    }
}