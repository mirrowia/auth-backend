package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.application.mapper.entity.ApplicationMapper;
import ar.mirrow.auth.domain.model.Application;
import ar.mirrow.auth.domain.repository.ApplicationRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.ApplicationEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ApplicationRepositoryImpl
        implements ApplicationRepository {

    private final ApplicationJpaRepository jpaRepository;
    private final ApplicationMapper applicationMapper;

    @Override
    public Optional<Application> findById(Long id) {

        return jpaRepository.findById(id)
                .map(applicationMapper::toDomain);
    }

    @Override
    public Optional<Application> findByCode(String code) {

        return jpaRepository.findByCode(code)
                .map(applicationMapper::toDomain);
    }

    @Override
    public List<Application> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(applicationMapper::toDomain)
                .toList();
    }

    @Override
    public List<Application> findAllEnabled() {

        return jpaRepository.findAllByEnabledTrue()
                .stream()
                .map(applicationMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByCode(String code) {

        return jpaRepository.existsByCode(code);
    }

    @Override
    public Application save(Application application) {

        ApplicationEntity entity =
                applicationMapper.toEntity(application);

        ApplicationEntity saved =
                jpaRepository.save(entity);

        return applicationMapper.toDomain(saved);
    }
}