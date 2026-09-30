package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    List<User> findAll();

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    User save(User user);

    void delete(User user);

    void updateLastLogin(Long userId, LocalDateTime lastLogin);
}
