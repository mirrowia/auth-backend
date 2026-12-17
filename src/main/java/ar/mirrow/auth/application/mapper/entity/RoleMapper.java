package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.Role;
import ar.mirrow.auth.infrastructure.persistence.entity.RoleEntity;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public Role toDomain(RoleEntity entity) {

        if (entity == null) {
            return null;
        }

        return new Role(
                entity.getId(),
                entity.getName(),
                entity.getDescription()
        );
    }

    public RoleEntity toEntity(Role domain) {

        if (domain == null) {
            return null;
        }

        RoleEntity entity =
                new RoleEntity();

        entity.setId(domain.id());
        entity.setName(domain.name());
        entity.setDescription(domain.description());

        return entity;
    }
}