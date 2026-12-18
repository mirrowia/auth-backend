package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.UserReleaseSeen;
import ar.mirrow.auth.infrastructure.persistence.entity.UserReleaseSeenEntity;
import org.springframework.stereotype.Component;

@Component
public class UserReleaseSeenMapper {

    public UserReleaseSeen toDomain(
            UserReleaseSeenEntity entity
    ) {

        if (entity == null) {
            return null;
        }

        return new UserReleaseSeen(
                entity.getId(),
                entity.getUser().getId(),
                entity.getApplication().getId(),
                entity.getApplication().getCode(),
                entity.getLastSeenVersion(),
                entity.getSeenAt()
        );
    }
}
