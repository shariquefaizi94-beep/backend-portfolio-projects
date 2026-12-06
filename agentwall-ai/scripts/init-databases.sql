-- Creates one database (and matching role) per service that owns its own schema.
-- Each service's application.yml datasource.username/password defaults match these.

CREATE USER gateway_user WITH PASSWORD 'gateway_pass';
CREATE DATABASE gateway_db OWNER gateway_user;

CREATE USER policy_user WITH PASSWORD 'policy_pass';
CREATE DATABASE policy_db OWNER policy_user;

CREATE USER ledger_user WITH PASSWORD 'ledger_pass';
CREATE DATABASE ledger_db OWNER ledger_user;
