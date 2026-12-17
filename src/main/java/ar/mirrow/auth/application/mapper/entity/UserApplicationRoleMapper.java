package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.infrastructure.persistence.entity.UserApplicationRoleEntity;
import org.springframework.stereotype.Component;

@Component
public class UserApplicationRoleMapper {

    public UserApplicationRole toDomain(
            UserApplicationRoleEntity entity
    ) {
        if (entity == null) {
            return null;
        }

        return new UserApplicationRole(
                entity.getUser().getId(),
                entity.getApplication().getId(),
                entity.getRole().getId()
        );
    }
}