-- Needed so that ad_account can reference (client, agency) together.
ALTER TABLE client ADD CONSTRAINT uk_client_id_agency UNIQUE (id, agency_id);

CREATE TABLE ad_account (
                            id                  uuid         PRIMARY KEY,
                            agency_id           uuid         NOT NULL,
                            client_id           uuid         NOT NULL,
                            platform            varchar(20)  NOT NULL,
                            external_account_id varchar(64)  NOT NULL,
                            display_name        varchar(150) NOT NULL,
                            connection_status   varchar(20)  NOT NULL,
                            last_synced_at      timestamptz,
                            created_at          timestamptz  NOT NULL,
                            updated_at          timestamptz  NOT NULL,
                            CONSTRAINT fk_ad_account_client
                                FOREIGN KEY (client_id, agency_id) REFERENCES client (id, agency_id),
                            CONSTRAINT ck_ad_account_platform
                                CHECK (platform IN ('META', 'GOOGLE')),
                            CONSTRAINT ck_ad_account_connection_status
                                CHECK (connection_status IN ('CONNECTED', 'EXPIRED', 'ERROR'))
);

CREATE UNIQUE INDEX uk_ad_account_agency_platform_external
    ON ad_account (agency_id, platform, external_account_id);
CREATE INDEX idx_ad_account_agency_client ON ad_account (agency_id, client_id);