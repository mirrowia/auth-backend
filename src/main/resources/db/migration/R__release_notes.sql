-- Generado por scripts/release-notes.mjs (pnpm release:publicar) en el frontend.
-- No editar a mano: editar release-notes.json y volver a publicar.
--
-- Migración repetible: Flyway la vuelve a ejecutar cada vez que cambia.
-- Reemplaza todas las novedades por las versiones y cambios visibles.

DELETE FROM release_change;
DELETE FROM release_version;

INSERT INTO release_version (version, fecha) VALUES
    ('1.1.0', DATE '2026-12-18'),
    ('1.0.0', DATE '2026-12-18');

INSERT INTO release_change (version, orden, tipo, texto) VALUES
    ('1.1.0', 1, 'nuevo', 'Panel de novedades: un punto en cada aplicación avisa cuando hay cambios nuevos y podés ver qué cambió en cada versión.');
