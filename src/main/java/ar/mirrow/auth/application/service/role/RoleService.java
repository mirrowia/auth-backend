package ar.mirrow.auth.application.service.role;

import ar.mirrow.auth.application.dto.role.RoleCreateRequest;
import ar.mirrow.auth.application.dto.role.RoleResponse;
import ar.mirrow.auth.application.dto.role.RoleUpdateRequest;
import ar.mirrow.auth.application.exception.role.RoleNameAlreadyExistsException;
import ar.mirrow.auth.application.exception.role.RoleNotFoundException;
import ar.mirrow.auth.application.mapper.dto.RoleDtoMapper;
import ar.mirrow.auth.domain.model.Role;
import ar.mirrow.auth.domain.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleDtoMapper roleDtoMapper;


    // ============================================================
    // CREAR
    // ============================================================

    public RoleResponse create(
            RoleCreateRequest request
    ) {

        validateNameNotExists(
                request.name()
        );

        Role role =
                new Role(
                        null,
                        request.name(),
                        request.description()
                );

        Role savedRole =
                roleRepository.save(role);

        return roleDtoMapper.toResponse(
                savedRole
        );
    }


    // ============================================================
    // LISTAR
    // ============================================================

    public List<RoleResponse> findAll() {

        return roleRepository.findAll()
                .stream()
                .map(roleDtoMapper::toResponse)
                .toList();
    }


    // ============================================================
    // BUSCAR POR ID
    // ============================================================

    public RoleResponse findById(Long id) {

        Role role =
                roleRepository.findById(id)
                        .orElseThrow(() ->
                                new RoleNotFoundException(id)
                        );

        return roleDtoMapper.toResponse(
                role
        );
    }


    // ============================================================
    // ACTUALIZAR
    // ============================================================

    public RoleResponse update(
            Long id,
            RoleUpdateRequest request
    ) {

        Role existingRole =
                roleRepository.findById(id)
                        .orElseThrow(() ->
                                new RoleNotFoundException(id)
                        );

        if (request.name() != null
                && !request.name()
                .equals(existingRole.name())) {

            validateNameNotExists(
                    request.name()
            );
        }

        Role updatedRole =
                new Role(

                        existingRole.id(),

                        request.name() != null
                                ? request.name()
                                : existingRole.name(),

                        request.description() != null
                                ? request.description()
                                : existingRole.description()
                );

        Role savedRole =
                roleRepository.save(
                        updatedRole
                );

        return roleDtoMapper.toResponse(
                savedRole
        );
    }


    // ============================================================
    // ELIMINAR
    // ============================================================

    public void delete(Long id) {

        Role role =
                roleRepository.findById(id)
                        .orElseThrow(() ->
                                new RoleNotFoundException(id)
                        );

        roleRepository.delete(role);
    }


    // ============================================================
    // VALIDACIONES
    // ============================================================

    private void validateNameNotExists(
            String name
    ) {

        if (roleRepository.existsByName(name)) {

            throw new RoleNameAlreadyExistsException(
                    name
            );
        }
    }
}