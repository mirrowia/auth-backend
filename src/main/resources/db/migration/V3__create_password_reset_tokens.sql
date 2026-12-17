CREATE TABLE password_reset_tokens (
                                       id BIGSERIAL PRIMARY KEY,

                                       user_id BIGINT NOT NULL,

                                       token_hash VARCHAR(64) NOT NULL,

                                       expires_at TIMESTAMP NOT NULL,

                                       used_at TIMESTAMP NULL,

                                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                       CONSTRAINT password_reset_tokens_token_hash_key
                                           UNIQUE (token_hash),

                                       CONSTRAINT fk_password_reset_tokens_user
                                           FOREIGN KEY (user_id)
                                               REFERENCES users(id)
);