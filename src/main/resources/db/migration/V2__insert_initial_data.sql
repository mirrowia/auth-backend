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
        'SUPERADMIN',
        'Administrador técnico de la aplicación'
    ),
    (
        2,
        'ADMIN',
        'Administrador funcional de la aplicación'
    ),
    (
        3,
        'USER',
        'Usuario operativo de la aplicación'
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
        'Andres',
        'Isella',
        'andresisella@gmail.com',
        'mirrow',
        '$2a$10$HBgTWYflYGzKbkPHMqJwQeGdXOy1Tb5kXIsNrkPRPDoed1OeYAmR2',
        true,
        '2026-09-27 13:14:28.408843',
        '2026-09-13 02:29:39.504113',
        '2026-09-21 22:58:57.053608'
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
    (1, 2, 1);

-- ============================================================
-- SYNCHRONIZE SEQUENCES
-- ============================================================

SELECT setval('users_id_seq', MAX(id))
FROM users;

SELECT setval('applications_id_seq', MAX(id))
FROM applications;

SELECT setval('roles_id_seq', MAX(id))
FROM roles;

SELECT setval(
               'refresh_tokens_id_seq',
               COALESCE(MAX(id), 1)
       )
FROM refresh_tokens;