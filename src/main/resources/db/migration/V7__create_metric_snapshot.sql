-- Needed so that metric_snapshot can reference (ad_account, agency) together.
ALTER TABLE ad_account ADD CONSTRAINT uk_ad_account_id_agency UNIQUE (id, agency_id);

CREATE TABLE metric_snapshot (
                                 id                   uuid          PRIMARY KEY,
                                 agency_id            uuid          NOT NULL,
                                 ad_account_id        uuid          NOT NULL,
                                 campaign_external_id varchar(64)   NOT NULL,
                                 campaign_name        varchar(200)  NOT NULL,
                                 metric_date          date          NOT NULL,
                                 spend                numeric(14,2) NOT NULL,
                                 impressions          bigint        NOT NULL,
                                 clicks               bigint        NOT NULL,
                                 conversions          numeric(14,2) NOT NULL,
                                 conversion_value     numeric(14,2) NOT NULL,
                                 created_at           timestamptz   NOT NULL,
                                 updated_at           timestamptz   NOT NULL,
                                 CONSTRAINT fk_metric_snapshot_ad_account
                                     FOREIGN KEY (ad_account_id, agency_id) REFERENCES ad_account (id, agency_id) ON DELETE CASCADE,
                                 CONSTRAINT ck_metric_snapshot_non_negative
                                     CHECK (spend >= 0 AND impressions >= 0 AND clicks >= 0 AND conversions >= 0 AND conversion_value >= 0)
);

CREATE UNIQUE INDEX uk_metric_snapshot_account_campaign_date
    ON metric_snapshot (ad_account_id, campaign_external_id, metric_date);
CREATE INDEX idx_metric_snapshot_account_date
    ON metric_snapshot (ad_account_id, metric_date);