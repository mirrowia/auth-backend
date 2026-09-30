-- ============================================================
-- USERS
-- ============================================================

CREATE SEQUENCE users_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE users (
                       id BIGINT NOT NULL DEFAULT nextval('users_id_seq'::regclass),
                       name VARCHAR,
                       last_name VARCHAR,
                       email VARCHAR,
                       username VARCHAR NOT NULL,
                       password VARCHAR NOT NULL,
                       enabled BOOLEAN NOT NULL DEFAULT true,
                       last_login TIMESTAMP,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP,

                       CONSTRAINT users_pkey
                           PRIMARY KEY (id),

                       CONSTRAINT users_email_key
                           UNIQUE (email),

                       CONSTRAINT users_username_key
                           UNIQUE (username)
);

ALTER SEQUENCE users_id_seq
    OWNED BY users.id;


-- ============================================================
-- APPLICATIONS
-- ============================================================

CREATE SEQUENCE applications_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE applications (
                              id BIGINT NOT NULL DEFAULT nextval('applications_id_seq'::regclass),
                              name VARCHAR NOT NULL,
                              code VARCHAR NOT NULL,
                              description VARCHAR,
                              enabled BOOLEAN NOT NULL DEFAULT true,
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT applications_pkey
                                  PRIMARY KEY (id),

                              CONSTRAINT applications_code_key
                                  UNIQUE (code),

                              CONSTRAINT applications_name_key
                                  UNIQUE (name)
);

ALTER SEQUENCE applications_id_seq
    OWNED BY applications.id;


-- ============================================================
-- ROLES
-- ============================================================

CREATE SEQUENCE roles_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE roles (
                       id BIGINT NOT NULL DEFAULT nextval('roles_id_seq'::regclass),
                       name VARCHAR NOT NULL,
                       description VARCHAR,

                       CONSTRAINT roles_pkey
                           PRIMARY KEY (id),

                       CONSTRAINT roles_name_key
                           UNIQUE (name)
);

ALTER SEQUENCE roles_id_seq
    OWNED BY roles.id;


-- ============================================================
-- USERS_APPLICATIONS
-- ============================================================

CREATE TABLE users_applications (
                                    user_id BIGINT NOT NULL,
                                    application_id BIGINT NOT NULL,

                                    CONSTRAINT users_applications_pkey
                                        PRIMARY KEY (user_id, application_id),

                                    CONSTRAINT fk_users_applications_user
                                        FOREIGN KEY (user_id)
                                            REFERENCES users(id),

                                    CONSTRAINT fk_users_applications_application
                                        FOREIGN KEY (application_id)
                                            REFERENCES applications(id)
);


-- ============================================================
-- USER_APPLICATION_ROLES
-- ============================================================

CREATE TABLE user_application_roles (
                                        user_id BIGINT NOT NULL,
                                        application_id BIGINT NOT NULL,
                                        role_id BIGINT NOT NULL,

                                        CONSTRAINT user_application_roles_pkey
                                            PRIMARY KEY (user_id, application_id, role_id),

                                        CONSTRAINT fk_uar_user
                                            FOREIGN KEY (user_id)
                                                REFERENCES users(id),

                                        CONSTRAINT fk_uar_application
                                            FOREIGN KEY (application_id)
                                                REFERENCES applications(id),

                                        CONSTRAINT fk_uar_role
                                            FOREIGN KEY (role_id)
                                                REFERENCES roles(id)
);


-- ============================================================
-- REFRESH_TOKENS
-- ============================================================

CREATE SEQUENCE refresh_tokens_id_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE refresh_tokens (
                                id BIGINT NOT NULL DEFAULT nextval('refresh_tokens_id_seq'::regclass),
                                user_id BIGINT NOT NULL,
                                token_hash VARCHAR NOT NULL,
                                expires_at TIMESTAMP NOT NULL,
                                revoked BOOLEAN NOT NULL DEFAULT false,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                application_id BIGINT,

                                CONSTRAINT refresh_tokens_pkey
                                    PRIMARY KEY (id),

                                CONSTRAINT refresh_tokens_token_hash_key
                                    UNIQUE (token_hash),

                                CONSTRAINT fk_refresh_tokens_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES users(id),

                                CONSTRAINT fk_refresh_tokens_application
                                    FOREIGN KEY (application_id)
                                        REFERENCES applications(id)
);

ALTER SEQUENCE refresh_tokens_id_seq
    OWNED BY refresh_tokens.id;