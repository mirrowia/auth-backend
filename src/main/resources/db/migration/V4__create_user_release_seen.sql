-- ============================================================
-- NOVEDADES: ÚLTIMA VERSIÓN VISTA POR USUARIO Y APLICACIÓN
-- ============================================================
-- Las notas de versión viven en el repositorio de cada frontend
-- (release-notes.json). Acá solo se guarda hasta qué versión
-- vio las novedades cada usuario, para mostrar el punto rojo
-- en el portal cuando hay una versión posterior.

CREATE TABLE user_release_seen (
    id BIGSERIAL PRIMARY KEY,

    user_id BIGINT NOT NULL,

    application_id BIGINT NOT NULL,

    last_seen_version VARCHAR(20) NOT NULL,

    seen_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT user_release_seen_user_application_key
        UNIQUE (user_id, application_id),

    CONSTRAINT fk_user_release_seen_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

    CONSTRAINT fk_user_release_seen_application
        FOREIGN KEY (application_id)
            REFERENCES applications(id)
            ON DELETE CASCADE
);
