package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.RoleMapper;
import ar.mirrow.auth.domain.model.Role;
import ar.mirrow.auth.domain.repository.RoleRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.RoleEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RoleRepositoryImpl
        implements RoleRepository {

    private final RoleJpaRepository jpaRepository;
    private final RoleMapper roleMapper;

    @Override
    public Optional<Role> findById(Long id) {

        return jpaRepository.findById(id)
                .map(roleMapper::toDomain);
    }

    @Override
    public Optional<Role> findByName(String name) {

        return jpaRepository.findByName(name)
                .map(roleMapper::toDomain);
    }

    @Override
    public List<Role> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(roleMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {

        return jpaRepository.existsByName(name);
    }

    @Override
    public Role save(Role role) {

        RoleEntity entity =
                roleMapper.toEntity(role);

        RoleEntity saved =
                jpaRepository.save(entity);

        return roleMapper.toDomain(saved);
    }

    @Override
    public void delete(Role role) {

        RoleEntity entity =
                roleMapper.toEntity(role);

        jpaRepository.delete(entity);
    }
}
