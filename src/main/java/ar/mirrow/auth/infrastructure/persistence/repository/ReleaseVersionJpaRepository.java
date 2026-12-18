package ar.mirrow.auth.infrastructure.persistence.repository;

import ar.mirrow.auth.infrastructure.persistence.entity.ReleaseVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReleaseVersionJpaRepository
        extends JpaRepository<ReleaseVersionEntity, String> {

    /** Versiones con sus cambios en una sola consulta. */
    @Query("SELECT DISTINCT v FROM ReleaseVersionEntity v LEFT JOIN FETCH v.cambios")
    List<ReleaseVersionEntity> findAllWithCambios();
}
