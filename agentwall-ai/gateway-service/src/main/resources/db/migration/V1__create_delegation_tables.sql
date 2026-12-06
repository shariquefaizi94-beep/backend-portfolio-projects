CREATE TABLE delegations (
    id                VARCHAR(32)  PRIMARY KEY,
    subject_spiffe_id VARCHAR(256) NOT NULL,
    target_tool       VARCHAR(128) NOT NULL,
    policy_id         VARCHAR(128),
    issued_at         TIMESTAMPTZ  NOT NULL,
    expires_at        TIMESTAMPTZ  NOT NULL,
    revoked_at        TIMESTAMPTZ
);

CREATE INDEX idx_delegation_subject ON delegations (subject_spiffe_id);

CREATE TABLE delegation_requested_scopes (
    delegation_id VARCHAR(32) NOT NULL REFERENCES delegations (id),
    scope         VARCHAR(64) NOT NULL
);

CREATE TABLE delegation_granted_scopes (
    delegation_id VARCHAR(32) NOT NULL REFERENCES delegations (id),
    scope         VARCHAR(64) NOT NULL
);
