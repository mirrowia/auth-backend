package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.Role;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    Optional<Role> findById(Long id);

    Optional<Role> findByName(String name);

    List<Role> findAll();

    boolean existsByName(String name);

    Role save(Role role);

    void delete(Role role);
}