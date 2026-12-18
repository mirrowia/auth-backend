package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.domain.model.ReleaseChange;
import ar.mirrow.auth.domain.model.ReleaseVersion;
import ar.mirrow.auth.domain.repository.ReleaseVersionRepository;
import ar.mirrow.auth.infrastructure.persistence.entity.ReleaseVersionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReleaseVersionRepositoryImpl implements ReleaseVersionRepository {

    private final ReleaseVersionJpaRepository jpaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReleaseVersion> obtenerVersiones() {
        return jpaRepository.findAllWithCambios()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private ReleaseVersion toDomain(ReleaseVersionEntity entity) {
        return new ReleaseVersion(
                entity.getVersion(),
                entity.getFecha(),
                entity.getCambios()
                        .stream()
                        .map(cambio -> new ReleaseChange(cambio.getTipo(), cambio.getTexto()))
                        .toList()
        );
    }
}
