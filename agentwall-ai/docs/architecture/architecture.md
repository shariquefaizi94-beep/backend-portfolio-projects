# AgentWall AI — Architecture

## Components

```
                         ┌─────────────────────────────────────────────┐
                         │                 Agent                        │
                         └───────────────────────┬───────────────────────┘
                                                  │ POST /v1/delegations
                                                  ▼
                         ┌─────────────────────────────────────────────┐
                         │           gateway-service (:8080)            │
                         │  the only component an agent talks to       │
                         └───┬──────────────┬──────────────┬────────────┘
                   attest    │       policy │       issuer │
             ┌───────────────┘      ┌───────┘      ┌───────┘
             ▼                      ▼                      ▼
   ┌─────────────────┐    ┌──────────────────┐   ┌──────────────────┐
   │ attest-service   │    │ policy-service    │   │ issuer-service    │
   │ (:8081)          │    │ (:8082) + OPA     │   │ (:8083)           │
   │ resolves the     │    │ (:8181)           │   │ mints the signed  │
   │ caller's SPIFFE  │    │ evaluates Rego,   │   │ warrant, serves   │
   │ ID from its SVID │    │ returns grant/deny│   │ the JWKS          │
   └─────────────────┘    └──────────────────┘   └──────────────────┘
                                                  │
                                                  │ publishes every REQUEST /
                                                  │ GRANT / DENY / REVOKE event
                                                  ▼
                                      ┌──────────────────────┐
                                      │  Kafka (agentwall.    │
                                      │  ledger.raw)          │
                                      └──────────┬────────────┘
                                                  │ single consumer
                                                  ▼
                                      ┌──────────────────────┐
                                      │  ledger-service        │
                                      │  (:8084)               │
                                      │  hash-chains + persists│
                                      │  to Postgres, serves   │
                                      │  GET /v1/ledger        │
                                      └──────────────────────┘

   ┌──────────────────────┐
   │  admin-service (:8085) │  thin REST over policy-service + ledger-service;
   │                        │  a browser UI over the same two calls is Day 8-30 scope
   └──────────────────────┘
```

## Why one broker in front of every call

Every agent-to-tool call is required to go through `gateway-service` first. That is
the entire value proposition: instead of each tool integration inventing its own
auth, every call carries a short-lived, scoped, revocable warrant that any
downstream tool can verify against the issuer's published JWKS without calling
back to AgentWall AI on the hot path.

## What is, and is not, built in this v1 proof-of-concept

| Area | v1 (this repository) | Day 8-30 follow-up |
|---|---|---|
| Workload identity | `attest-service` checks the SVID is a well-formed, trust-domain-matching `spiffe://` string | Real SPIRE Server integration: verify the SVID's X.509/JWT signature against a live trust bundle |
| Policy | Real OPA, evaluating a bundled demo Rego policy | Policy authoring UI, policy versioning/rollback, per-tenant bundles |
| Token issuance | Real signed RS256 JWTs, real JWKS endpoint | Key rotation with overlapping validity windows |
| Ledger | Real hash chain, real Kafka transport, real Postgres-backed audit query | SIEM forwarding, Elasticsearch-backed free-text search |
| Admin | Working REST API (author policy, search ledger) | Browser UI |

Each service is independently deployable and independently scalable; `gateway-service`
and `issuer-service` are the only components on the hot path of every call, so they
are the ones to scale first in a real deployment.
