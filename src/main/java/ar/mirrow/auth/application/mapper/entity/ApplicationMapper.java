package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.Application;
import ar.mirrow.auth.infrastructure.persistence.entity.ApplicationEntity;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public Application toDomain(ApplicationEntity entity) {

        if (entity == null) {
            return null;
        }

        return new Application(
                entity.getId(),
                entity.getName(),
                entity.getCode(),
                entity.getDescription(),
                entity.isEnabled(),
                entity.getCreatedAt()
        );
    }

    public ApplicationEntity toEntity(Application domain) {

        if (domain == null) {
            return null;
        }

        ApplicationEntity entity =
                new ApplicationEntity();

        entity.setId(domain.id());
        entity.setName(domain.name());
        entity.setCode(domain.code());
        entity.setDescription(domain.description());
        entity.setEnabled(domain.enabled());
        entity.setCreatedAt(domain.createdAt());

        return entity;
    }
}