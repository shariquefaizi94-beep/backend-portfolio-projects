CREATE TABLE ledger_events (
    seq              BIGSERIAL PRIMARY KEY,
    event_type       VARCHAR(16)  NOT NULL,
    delegation_id    VARCHAR(128),
    subject_spiffe_id VARCHAR(256) NOT NULL,
    target_tool      VARCHAR(128),
    policy_id        VARCHAR(128),
    payload          TEXT         NOT NULL,
    prev_hash        VARCHAR(64)  NOT NULL,
    hash             VARCHAR(64)  NOT NULL,
    event_timestamp  TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_ledger_subject ON ledger_events (subject_spiffe_id);
CREATE INDEX idx_ledger_tool ON ledger_events (target_tool);
CREATE INDEX idx_ledger_timestamp ON ledger_events (event_timestamp);
