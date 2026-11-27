CREATE TABLE client (
                        id          UUID         PRIMARY KEY,
                        agency_id   UUID         NOT NULL,
                        name        VARCHAR(150) NOT NULL,
                        currency    VARCHAR(3)   NOT NULL,
                        timezone    VARCHAR(50)  NOT NULL,
                        created_at  TIMESTAMPTZ  NOT NULL,
                        updated_at  TIMESTAMPTZ  NOT NULL,
                        CONSTRAINT fk_client_agency FOREIGN KEY (agency_id) REFERENCES agency (id)
);

CREATE UNIQUE INDEX uk_client_agency_name_lower ON client (agency_id, lower(name));