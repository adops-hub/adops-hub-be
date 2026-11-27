CREATE TABLE app_user (
                          id            UUID         PRIMARY KEY,
                          agency_id     UUID         NOT NULL,
                          name          VARCHAR(150) NOT NULL,
                          email         VARCHAR(254) NOT NULL,
                          password_hash VARCHAR(100) NOT NULL,
                          role          VARCHAR(20)  NOT NULL,
                          active        BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at    TIMESTAMPTZ  NOT NULL,
                          updated_at    TIMESTAMPTZ  NOT NULL,
                          CONSTRAINT fk_app_user_agency FOREIGN KEY (agency_id) REFERENCES agency (id),
                          CONSTRAINT ck_app_user_role CHECK (role IN ('ADMIN', 'MANAGER', 'VIEWER'))
);

CREATE UNIQUE INDEX uk_app_user_email_lower ON app_user (lower(email));
CREATE INDEX idx_app_user_agency_id ON app_user (agency_id);