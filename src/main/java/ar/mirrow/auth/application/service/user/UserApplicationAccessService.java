package ar.mirrow.auth.application.service.user;

import ar.mirrow.auth.application.dto.application.ApplicationResponse;
import ar.mirrow.auth.application.dto.role.RoleResponse;
import ar.mirrow.auth.application.dto.user.UserApplicationAccessRequest;
import ar.mirrow.auth.domain.model.Application;
import ar.mirrow.auth.domain.model.Role;
import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import ar.mirrow.auth.domain.repository.ApplicationRepository;
import ar.mirrow.auth.domain.repository.RoleRepository;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserApplicationAccessService {

    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final RoleRepository roleRepository;
    private final UserApplicationRoleRepository userApplicationRoleRepository;

    public List<UserApplicationRoleDetail> findByUserId(Long userId) {

        validateUser(userId);

        return userApplicationRoleRepository.findDetailsByUserId(userId);
    }

    @Transactional
    public void update(
            Long userId,
            List<UserApplicationAccessRequest> requests
    ) {

        validateUser(userId);

        List<UserApplicationRole> current =
                userApplicationRoleRepository.findByUserId(userId);

        for (UserApplicationRole existing : current) {

            boolean stillExists =
                    requests.stream()
                            .anyMatch(request ->
                                    request.applicationId()
                                            .equals(existing.applicationId())
                                            && request.roleId()
                                            .equals(existing.roleId())
                            );

            if (!stillExists) {
                userApplicationRoleRepository.delete(
                        existing.userId(),
                        existing.applicationId(),
                        existing.roleId()
                );
            }
        }

        for (UserApplicationAccessRequest request : requests) {

            validateApplication(request.applicationId());
            validateRole(request.roleId());

            if (!userApplicationRoleRepository.exists(
                    userId,
                    request.applicationId(),
                    request.roleId()
            )) {

                userApplicationRoleRepository.save(
                        new UserApplicationRole(
                                userId,
                                request.applicationId(),
                                request.roleId()
                        )
                );
            }
        }
    }

    private void validateUser(Long userId) {

        userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado: " + userId
                        )
                );
    }

    private Application validateApplication(Long applicationId) {

        return applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Aplicación no encontrada: " + applicationId
                        )
                );
    }

    private Role validateRole(Long roleId) {

        return roleRepository.findById(roleId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Rol no encontrado: " + roleId
                        )
                );
    }

    private ApplicationResponse toApplicationResponse(
            Application application
    ) {

        return new ApplicationResponse(
                application.id(),
                application.name(),
                application.code(),
                application.description(),
                application.enabled(),
                application.createdAt()
        );
    }

    private RoleResponse toRoleResponse(Role role) {

        return new RoleResponse(
                role.id(),
                role.name(),
                role.description()
        );
    }
}