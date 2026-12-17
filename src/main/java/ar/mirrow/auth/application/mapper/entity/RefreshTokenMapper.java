package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.RefreshToken;
import ar.mirrow.auth.infrastructure.persistence.entity.RefreshTokenEntity;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenMapper {

    public RefreshToken toDomain(
            RefreshTokenEntity entity
    ) {

        if (entity == null) {
            return null;
        }

        return new RefreshToken(
                entity.getId(),
                entity.getUser().getId(),
                entity.getApplication().getId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.isRevoked(),
                entity.getCreatedAt()
        );
    }

    public RefreshTokenEntity toEntity(
            RefreshToken domain
    ) {

        if (domain == null) {
            return null;
        }

        RefreshTokenEntity entity =
                new RefreshTokenEntity();

        entity.setId(domain.id());
        entity.setTokenHash(domain.tokenHash());
        entity.setExpiresAt(domain.expiresAt());
        entity.setRevoked(domain.revoked());
        entity.setCreatedAt(domain.createdAt());

        return entity;
    }
}