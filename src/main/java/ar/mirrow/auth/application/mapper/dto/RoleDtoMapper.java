package ar.mirrow.auth.application.mapper.dto;

import ar.mirrow.auth.application.dto.role.RoleResponse;
import ar.mirrow.auth.domain.model.Role;
import org.springframework.stereotype.Component;

@Component
public class RoleDtoMapper {

    public RoleResponse toResponse(
            Role role
    ) {

        if (role == null) {
            return null;
        }

        return new RoleResponse(
                role.id(),
                role.name(),
                role.description()
        );
    }
}