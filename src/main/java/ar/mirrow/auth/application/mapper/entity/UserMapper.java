package ar.mirrow.auth.application.mapper.entity;

import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toDomain(UserEntity entity) {

        if (entity == null) {
            return null;
        }

        return new User(
                entity.getId(),
                entity.getName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getUsername(),
                entity.getPassword(),
                entity.isEnabled(),
                entity.getLastLogin(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public UserEntity toEntity(User domain) {

        if (domain == null) {
            return null;
        }

        UserEntity entity = new UserEntity();

        entity.setId(domain.id());
        entity.setName(domain.name());
        entity.setLastName(domain.lastName());
        entity.setEmail(domain.email());
        entity.setUsername(domain.username());
        entity.setPassword(domain.password());
        entity.setEnabled(domain.enabled());
        entity.setLastLogin(domain.lastLogin());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());

        return entity;
    }
}