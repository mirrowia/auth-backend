-- ============================================================
-- APPLICATIONS
-- ============================================================

INSERT INTO applications (
    id,
    name,
    code,
    description,
    enabled,
    created_at
)
VALUES
    (
        1,
        'Pago de Proveedores',
        'PAGO_PROVEEDORES',
        'Sistema de gestión y pago de proveedores',
        true,
        '2026-09-13 02:29:39.502908'
    ),
    (
        2,
        'Interbanking',
        'INTERBANKING',
        'Sistema de generación y gestión de archivos Interbanking',
        true,
        '2026-09-13 02:29:39.502908'
    ),
    (
        3,
        'Auth',
        'AUTH',
        'Sistema central de autenticación y autorización',
        true,
        '2026-09-15 18:23:37.990427'
    );


-- ============================================================
-- ROLES
-- ============================================================

INSERT INTO roles (
    id,
    name,
    description
)
VALUES
    (
        1,
        'ADMIN',
        'Administrador de la aplicación'
    ),
    (
        2,
        'OPERADOR',
        'Usuario operador'
    ),
    (
        3,
        'CONSULTA',
        'Usuario con permisos de consulta'
    );


-- ============================================================
-- USERS
-- ============================================================

INSERT INTO users (
    id,
    name,
    last_name,
    email,
    username,
    password,
    enabled,
    last_login,
    created_at,
    updated_at
)
VALUES
    (
        1,
        'Mirrow',
        'Admin',
        'admin@mirrow.com',
        'mirrow',
        '$2a$10$HBgTWYflYGzKbkPHMqJwQeGdXOy1Tb5kXIsNrkPRPDoed1OeYAmR2',
        true,
        '2026-09-27 13:14:28.408843',
        '2026-09-13 02:29:39.504113',
        '2026-09-21 22:58:57.053608'
    ),
    (
        2,
        'Andres',
        'Isella',
        'mirrow-a@hotmail.com',
        'lestian',
        '$2a$10$5vTz0BCDn/5Sfikh28MUzehZzz40a.tOJZKozTTnDCUIle2BH30t.',
        false,
        '2026-09-26 10:37:06.331403',
        '2026-09-15 18:11:47.440768',
        '2026-09-26 12:54:42.490839'
    ),
    (
        3,
        'Andres',
        'Isella',
        'andresisella@gmail.com',
        'andres',
        '$2a$10$iyajU2StcKEvRVXET/d8h.HVzP/YATUh07O6DHgqNnLnZyJzZ4yeO',
        true,
        '2026-09-26 13:16:56.706133',
        '2026-09-25 22:58:59.280715',
        '2026-09-26 13:01:46.416392'
    );

-- ============================================================
-- USERS_APPLICATIONS
-- ============================================================

INSERT INTO users_applications (
    user_id,
    application_id
)
VALUES
    (1, 1),
    (1, 2);


-- ============================================================
-- USER_APPLICATION_ROLES
-- ============================================================

INSERT INTO user_application_roles (
    user_id,
    application_id,
    role_id
)
VALUES
    (1, 1, 1),
    (1, 2, 1),
    (1, 3, 1),
    (2, 1, 1),
    (3, 3, 3);


-- ============================================================
-- SYNCHRONIZE SEQUENCES
-- ============================================================

SELECT setval(
               'users_id_seq',
               (SELECT MAX(id) FROM users)
       );

SELECT setval(
               'applications_id_seq',
               (SELECT MAX(id) FROM applications)
       );

SELECT setval(
               'roles_id_seq',
               (SELECT MAX(id) FROM roles)
       );

SELECT setval(
               'refresh_tokens_id_seq',
               COALESCE(
                       (SELECT MAX(id) FROM refresh_tokens),
                       1
               )
       );