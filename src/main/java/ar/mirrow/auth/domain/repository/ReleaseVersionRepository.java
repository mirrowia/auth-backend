package ar.mirrow.auth.domain.repository;

import ar.mirrow.auth.domain.model.ReleaseVersion;

import java.util.List;

public interface ReleaseVersionRepository {

    /** Todas las versiones con sus cambios (sin orden garantizado entre versiones). */
    List<ReleaseVersion> obtenerVersiones();
}
