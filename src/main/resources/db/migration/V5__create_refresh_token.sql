CREATE TABLE refresh_token (
                               id         uuid         PRIMARY KEY,
                               user_id    uuid         NOT NULL,
                               family_id  uuid         NOT NULL,
                               token_hash varchar(64)  NOT NULL,
                               expires_at timestamptz  NOT NULL,
                               revoked_at timestamptz,
                               created_at timestamptz  NOT NULL,
                               updated_at timestamptz  NOT NULL,
                               CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES app_user (id)
);

CREATE UNIQUE INDEX uk_refresh_token_hash ON refresh_token (token_hash);
CREATE INDEX idx_refresh_token_family ON refresh_token (family_id);
CREATE INDEX idx_refresh_token_user ON refresh_token (user_id);