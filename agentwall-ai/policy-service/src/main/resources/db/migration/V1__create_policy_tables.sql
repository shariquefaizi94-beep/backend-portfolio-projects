CREATE TABLE policy_bundles (
    id          VARCHAR(128) PRIMARY KEY,
    rego_source TEXT         NOT NULL,
    version     INT          NOT NULL,
    created_by  VARCHAR(128) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL
);
