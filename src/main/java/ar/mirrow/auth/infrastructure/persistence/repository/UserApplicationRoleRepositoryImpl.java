package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.UserApplicationRoleMapper;
import ar.mirrow.auth.domain.model.UserApplicationRole;
import ar.mirrow.auth.domain.model.UserApplicationRoleDetail;
import ar.mirrow.auth.domain.repository.UserApplicationRoleRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.ApplicationEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.RoleEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.UserApplicationRoleEntity;
import ar.mirrow.auth.infrastructure.persistence.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserApplicationRoleRepositoryImpl
        implements UserApplicationRoleRepository {

    private final UserApplicationRoleJpaRepository jpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final ApplicationJpaRepository applicationJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final UserApplicationRoleMapper mapper;

    // ============================================================
    // BUSCAR POR USUARIO
    // ============================================================

    @Override
    public List<UserApplicationRole> findByUserId(
            Long userId
    ) {
        return jpaRepository
                .findByUserId(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ============================================================
    // BUSCAR POR APLICACIÓN
    // ============================================================

    @Override
    public List<UserApplicationRole> findByApplicationId(
            Long applicationId
    ) {
        return jpaRepository
                .findByApplicationId(applicationId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ============================================================
    // BUSCAR USUARIO + APLICACIÓN
    // ============================================================

    @Override
    public List<UserApplicationRole>
    findByUserIdAndApplicationId(
            Long userId,
            Long applicationId
    ) {
        return jpaRepository
                .findByUserIdAndApplicationId(
                        userId,
                        applicationId
                )
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ============================================================
    // VERIFICAR EXISTENCIA
    // ============================================================

    @Override
    public boolean exists(
            Long userId,
            Long applicationId,
            Long roleId
    ) {
        return jpaRepository
                .existsByUserIdAndApplicationIdAndRoleId(
                        userId,
                        applicationId,
                        roleId
                );
    }

    // ============================================================
    // GUARDAR
    // ============================================================

    @Override
    public UserApplicationRole save(
            UserApplicationRole domain
    ) {
        UserEntity user =
                userJpaRepository
                        .findById(domain.userId())
                        .orElseThrow();

        ApplicationEntity application =
                applicationJpaRepository
                        .findById(domain.applicationId())
                        .orElseThrow();

        RoleEntity role =
                roleJpaRepository
                        .findById(domain.roleId())
                        .orElseThrow();

        UserApplicationRoleEntity entity =
                new UserApplicationRoleEntity();

        entity.setUser(user);
        entity.setApplication(application);
        entity.setRole(role);

        UserApplicationRoleEntity saved =
                jpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    // ============================================================
    // ELIMINAR
    // ============================================================

    @Override
    public void delete(
            Long userId,
            Long applicationId,
            Long roleId
    ) {
        jpaRepository.deleteById(
                new ar.mirrow.auth.infrastructure.persistence.entity.UserApplicationRoleId(
                        userId,
                        applicationId,
                        roleId
                )
        );
    }

    // ============================================================
    // DETALLE POR USUARIO
    // ============================================================

    @Override
    public List<UserApplicationRoleDetail>
    findDetailsByUserId(
            Long userId
    ) {
        return jpaRepository
                .findByUserId(userId)
                .stream()
                .map(entity ->
                        new UserApplicationRoleDetail(
                                entity.getUser().getId(),
                                entity.getUser().getUsername(),

                                entity.getApplication().getId(),
                                entity.getApplication().getName(),
                                entity.getApplication().getCode(),

                                entity.getRole().getId(),
                                entity.getRole().getName()
                        )
                )
                .toList();
    }

    // ============================================================
    // DETALLE POR APLICACIÓN
    // ============================================================

    @Override
    public List<UserApplicationRoleDetail>
    findDetailsByApplicationId(
            Long applicationId
    ) {
        return jpaRepository
                .findByApplicationId(applicationId)
                .stream()
                .map(entity ->
                        new UserApplicationRoleDetail(
                                entity.getUser().getId(),
                                entity.getUser().getUsername(),

                                entity.getApplication().getId(),
                                entity.getApplication().getName(),
                                entity.getApplication().getCode(),

                                entity.getRole().getId(),
                                entity.getRole().getName()
                        )
                )
                .toList();
    }
}