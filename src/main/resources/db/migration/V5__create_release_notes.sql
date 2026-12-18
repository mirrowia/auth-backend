-- ============================================================
-- NOVEDADES (RELEASE NOTES)
-- ============================================================
-- Versiones de la aplicación y sus cambios visibles para el usuario.
-- Se exponen sin autenticación en GET /api/release-notes para que el
-- portal de Auth muestre el aviso de novedades.
--
-- El contenido lo carga R__release_notes.sql, que genera
-- `pnpm release:publicar` en el frontend a partir de release-notes.json.

CREATE TABLE release_version (
    version VARCHAR(20) PRIMARY KEY,

    fecha DATE NOT NULL
);

CREATE TABLE release_change (
    id BIGSERIAL PRIMARY KEY,

    version VARCHAR(20) NOT NULL,

    orden INTEGER NOT NULL,

    tipo VARCHAR(20) NOT NULL,

    texto VARCHAR(1000) NOT NULL,

    CONSTRAINT fk_release_change_version
        FOREIGN KEY (version)
            REFERENCES release_version(version)
            ON DELETE CASCADE,

    CONSTRAINT ck_release_change_tipo
        CHECK (tipo IN ('nuevo', 'mejora', 'correccion')),

    CONSTRAINT uk_release_change_version_orden
        UNIQUE (version, orden)
);
