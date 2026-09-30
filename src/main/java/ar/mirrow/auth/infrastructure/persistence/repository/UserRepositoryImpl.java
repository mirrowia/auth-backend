package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.UserMapper;
import ar.mirrow.auth.domain.model.User;
import ar.mirrow.auth.domain.repository.UserRepository;
import ar.mirrow.auth.infrastructure.persistence.repository.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(Long id) {

        return jpaRepository.findById(id)
                .map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {

        return jpaRepository.findByUsername(username)
                .map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {

        return jpaRepository.findByEmail(email)
                .map(userMapper::toDomain);
    }

    @Override
    public List<User> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(userMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByUsername(String username) {

        return jpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {

        return jpaRepository.existsByEmail(email);
    }

    @Override
    public User save(User user) {

        var entity = userMapper.toEntity(user);

        var saved = jpaRepository.save(entity);

        return userMapper.toDomain(saved);
    }

    @Override
    public void delete(User user) {

        var entity = userMapper.toEntity(user);

        jpaRepository.delete(entity);
    }

    @Override
    public void updateLastLogin(Long userId, LocalDateTime lastLogin) {

        jpaRepository.updateLastLogin(userId, lastLogin);
    }
}