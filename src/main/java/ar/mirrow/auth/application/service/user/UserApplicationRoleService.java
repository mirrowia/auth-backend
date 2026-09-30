package ar.mirrow.auth.application.service.user;

import ar.mirrow.auth.application.dto.user.UserApplicationRoleCreateRequest;
import ar.mirrow.auth.application.dto.user.UserApplicationRoleResponse;
import ar.mirrow.auth.application.exception.application.ApplicationNotFoundException;
import ar.mirrow.auth.application.exception.role.RoleNotFoundException;
import ar.mirrow.auth.application.exception.user.UserApplicationRoleAlreadyExistsException;
import ar.mirrow.auth.application.exception.user.UserApplicationRoleNotFoundException;
import ar.mirrow.auth.application.exception.user.UserNotFoundException;
import ar.mirrow.auth.application.mapper.dto.UserApplicationRoleDtoMapper;
import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.domain.repository.ApplicationRepository;
import ar.mirrow.auth.domain.repository.RoleRepository;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserApplicationRoleService {

    private final UserApplicationRoleRepository userApplicationRoleRepository;

    private final UserRepository userRepository;

    private final ApplicationRepository applicationRepository;

    private final RoleRepository roleRepository;

    private final UserApplicationRoleDtoMapper mapper;

    // ============================================================
    // ASIGNAR ROL
    // ============================================================

    public UserApplicationRoleResponse assign(
            UserApplicationRoleCreateRequest request
    ) {

        validateUser(request.userId());

        validateApplication(request.applicationId());

        validateRole(request.roleId());

        if (userApplicationRoleRepository.exists(
                request.userId(),
                request.applicationId(),
                request.roleId()
        )) {

            throw new UserApplicationRoleAlreadyExistsException(
                    request.userId(),
                    request.applicationId(),
                    request.roleId()
            );
        }

        UserApplicationRole relation =
                new UserApplicationRole(
                        request.userId(),
                        request.applicationId(),
                        request.roleId()
                );

        userApplicationRoleRepository.save(relation);

        return findDetail(
                request.userId(),
                request.applicationId(),
                request.roleId()
        );
    }

    // ============================================================
    // LISTAR ROLES DE UN USUARIO
    // ============================================================

    public List<UserApplicationRoleResponse>
    findByUserId(Long userId) {

        validateUser(userId);

        return userApplicationRoleRepository
                .findDetailsByUserId(userId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // LISTAR USUARIOS DE UNA APLICACIÓN
    // ============================================================

    public List<UserApplicationRoleResponse>
    findByApplicationId(Long applicationId) {

        validateApplication(applicationId);

        return userApplicationRoleRepository
                .findDetailsByApplicationId(applicationId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ============================================================
    // ELIMINAR ASIGNACIÓN
    // ============================================================

    public void delete(
            Long userId,
            Long applicationId,
            Long roleId
    ) {

        if (!userApplicationRoleRepository.exists(
                userId,
                applicationId,
                roleId
        )) {

            throw new UserApplicationRoleNotFoundException(
                    userId,
                    applicationId,
                    roleId
            );
        }

        userApplicationRoleRepository.delete(
                userId,
                applicationId,
                roleId
        );
    }

    // ============================================================
    // BUSCAR DETALLE
    // ============================================================

    private UserApplicationRoleResponse findDetail(
            Long userId,
            Long applicationId,
            Long roleId
    ) {

        return userApplicationRoleRepository
                .findDetailsByUserId(userId)
                .stream()
                .filter(detail ->
                        detail.applicationId()
                                .equals(applicationId)
                                && detail.roleId()
                                .equals(roleId)
                )
                .findFirst()
                .map(mapper::toResponse)
                .orElseThrow(() ->
                        new UserApplicationRoleNotFoundException(
                                userId,
                                applicationId,
                                roleId
                        )
                );
    }

    // ============================================================
    // VALIDAR USUARIO
    // ============================================================

    private void validateUser(Long userId) {

        userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException(userId)
                );
    }

    // ============================================================
    // VALIDAR APLICACIÓN
    // ============================================================

    private void validateApplication(
            Long applicationId
    ) {

        applicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new ApplicationNotFoundException(
                                applicationId
                        )
                );
    }

    // ============================================================
    // VALIDAR ROL
    // ============================================================

    private void validateRole(Long roleId) {

        roleRepository
                .findById(roleId)
                .orElseThrow(() ->
                        new RoleNotFoundException(roleId)
                );
    }
}