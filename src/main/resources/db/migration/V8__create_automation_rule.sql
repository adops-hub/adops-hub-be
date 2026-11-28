CREATE TABLE automation_rule (
                                 id                uuid          PRIMARY KEY,
                                 agency_id         uuid          NOT NULL,
                                 client_id         uuid          NOT NULL,
                                 name              varchar(150)  NOT NULL,
                                 metric            varchar(20)   NOT NULL,
                                 operator          varchar(30)   NOT NULL,
                                 threshold         numeric(14,4) NOT NULL,
                                 window_days       integer       NOT NULL,
                                 action            varchar(30)   NOT NULL,
                                 action_percent    numeric(5,2),
                                 mode              varchar(30)   NOT NULL,
                                 enabled           boolean       NOT NULL,
                                 last_simulated_at timestamptz,
                                 created_at        timestamptz   NOT NULL,
                                 updated_at        timestamptz   NOT NULL,
                                 CONSTRAINT fk_automation_rule_client
                                     FOREIGN KEY (client_id, agency_id) REFERENCES client (id, agency_id),
                                 CONSTRAINT ck_automation_rule_metric
                                     CHECK (metric IN ('SPEND', 'IMPRESSIONS', 'CLICKS', 'CONVERSIONS', 'CTR', 'CPC', 'CPA', 'ROAS')),
                                 CONSTRAINT ck_automation_rule_operator
                                     CHECK (operator IN ('GREATER_THAN', 'GREATER_THAN_OR_EQUAL', 'LESS_THAN', 'LESS_THAN_OR_EQUAL')),
                                 CONSTRAINT ck_automation_rule_action
                                     CHECK (action IN ('ALERT', 'PAUSE_CAMPAIGN', 'DECREASE_BUDGET', 'INCREASE_BUDGET')),
    CONSTRAINT ck_automation_rule_mode
        CHECK (mode IN ('DRY_RUN', 'ALERT_ONLY', 'REQUIRES_APPROVAL')),
    CONSTRAINT ck_automation_rule_threshold
        CHECK (threshold >= 0),
    CONSTRAINT ck_automation_rule_window_days
        CHECK (window_days BETWEEN 1 AND 30),
    -- budget actions need a percentage from 1 to 50; the other actions must not have one
    CONSTRAINT ck_automation_rule_action_percent CHECK (
        (action IN ('DECREASE_BUDGET', 'INCREASE_BUDGET') AND action_percent BETWEEN 1 AND 50)
        OR (action NOT IN ('DECREASE_BUDGET', 'INCREASE_BUDGET') AND action_percent IS NULL)),
    -- an ALERT has nothing to approve
    CONSTRAINT ck_automation_rule_alert_mode
        CHECK (NOT (action = 'ALERT' AND mode = 'REQUIRES_APPROVAL'))
);

CREATE UNIQUE INDEX uk_automation_rule_client_name_lower ON automation_rule (client_id, lower(name));
CREATE INDEX idx_automation_rule_agency_client ON automation_rule (agency_id, client_id);