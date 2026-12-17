package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.ApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationJpaRepository
        extends JpaRepository<ApplicationEntity, Long> {

    Optional<ApplicationEntity> findByCode(String code);

    List<ApplicationEntity> findAllByEnabledTrue();

    boolean existsByCode(String code);
}