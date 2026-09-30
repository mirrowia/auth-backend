package ar.mirrow.auth.application.mapper.dto;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import org.springframework.stereotype.Component;

@Component
public class UserApplicationRoleDtoMapper {

    public UserApplicationRoleResponse toResponse(
            UserApplicationRoleDetail detail
    ) {
        if (detail == null) {
            return null;
        }

        return new UserApplicationRoleResponse(
                detail.userId(),
                detail.username(),
                detail.applicationId(),
                detail.applicationName(),
                detail.applicationCode(),
                detail.roleId(),
                detail.roleName()
        );
    }
}