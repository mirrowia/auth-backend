package ar.mirrow.auth.application.mapper.dto;

import ar.mirrow.auth.application.dto.user.UserResponse;
import ar.mirrow.auth.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserDtoMapper {

    public UserResponse toResponse(User user) {

        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.id(),
                user.name(),
                user.lastName(),
                user.email(),
                user.username(),
                user.enabled(),
                user.lastLogin(),
                user.createdAt(),
                user.updatedAt()
        );
    }
}