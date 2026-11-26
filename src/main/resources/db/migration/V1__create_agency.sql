CREATE TABLE agency (
                        id              UUID         PRIMARY KEY,
                        name            VARCHAR(150) NOT NULL,
                        logo_url        VARCHAR(500),
                        primary_color   VARCHAR(7),
                        secondary_color VARCHAR(7),
                        created_at      TIMESTAMPTZ  NOT NULL,
                        updated_at      TIMESTAMPTZ  NOT NULL
);