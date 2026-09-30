package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository {

    Optional<Application> findById(Long id);

    Optional<Application> findByCode(String code);

    List<Application> findAll();

    List<Application> findAllEnabled();

    boolean existsByCode(String code);

    Application save(Application application);
}