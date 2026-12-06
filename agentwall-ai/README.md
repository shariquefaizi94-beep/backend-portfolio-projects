# AgentWall AI

The identity broker for AI agents. Every agent gets a short-lived, scoped,
revocable credential — never a shared API key.

AgentWall AI composes [SPIFFE/SPIRE](https://spiffe.io/) workload identity,
OAuth2 delegated authorization ([RFC 8693](https://www.rfc-editor.org/rfc/rfc8693)
token exchange) and policy-as-code ([Open Policy Agent](https://www.openpolicyagent.org/))
into one self-hostable broker, so every agent-to-tool call is authorized,
scoped and auditable by construction instead of by convention.

## 🎯 Why this exists

Non-human identities — API keys, service accounts, and now autonomous AI
agents — already outnumber human identities in the average enterprise, and
most of them run with static, over-permissioned credentials and little to no
governance. AI agents make this worse: an agent calling a tool is a dynamic,
often one-off delegation decision, not a long-lived service account, and
nothing in the standard OAuth2/OIDC stack models that well yet. AgentWall AI
is the missing piece in front of every agent-to-tool call:

```
Agent → AgentWall AI (attest → policy → issue) → short-lived warrant → Tool
```

The tool verifies the warrant against AgentWall AI's published JWKS with
**zero calls back to AgentWall AI on the hot path**.

## 🏗️ Architecture

Six independently deployable Spring Boot services, each doing one job:

- **gateway-service** (`:8080`) — mTLS ingress, the only component an agent talks to directly.
- **attest-service** (`:8081`) — resolves and verifies the caller's SPIFFE ID.
- **policy-service** (`:8082`) — embeds Open Policy Agent; evaluates Rego and returns the attenuated grant.
- **issuer-service** (`:8083`) — mints the signed warrant (RS256 JWT) and serves the JWKS.
- **ledger-service** (`:8084`) — Kafka consumer; hash-chains and persists every request/grant/deny/revoke event.
- **admin-service** (`:8085`) — REST API for policy authoring and ledger search.

See [`docs/architecture/architecture.md`](docs/architecture/architecture.md) for
the full diagram and an honest table of what is — and is not — built in this v1.

## 🔑 Core API

```
POST /v1/delegations        # agent requests a scoped warrant
  body: { subject_svid, target_tool, scopes[], max_duration_s }
  200: { warrant_jwt, expires_at, granted_scopes[] }
  403: { reason, policy_id }

POST /v1/delegations/{id}/revoke
GET  /v1/ledger?subject=&tool=&from=&to=     # audit query
GET  /v1/.well-known/jwks.json               # public keys for downstream verification
PUT  /v1/policies/{id}                       # admin: author a Rego policy
```

Every endpoint above is served by `gateway-service`, which fronts the other
five services — an agent or admin tool only ever calls port `8080`.

## 🚀 Quickstart (90 seconds)

```bash
# 1. Build every service's jar
cd agentwall-ai
mvn -DskipTests clean package

# 2. Bring up Postgres, Kafka, OPA and all six services
docker compose up -d --build

# 3. Request a warrant, inspect it, and query the ledger
./scripts/demo.sh
```

`scripts/demo.sh` requests a warrant for the bundled demo subject
(`spiffe://agentwall.local/agent/demo-agent` calling `demo-tool`), decodes the
returned JWT locally (no call back to AgentWall AI needed to read it), fetches
the JWKS a real downstream tool would verify against, and queries the ledger
for that subject.

## 🔐 Security model, briefly

| Threat | Mitigation |
|---|---|
| Spoofed agent identity | SVID presented at the gateway, verified by `attest-service` against the configured trust domain |
| Policy over-grant | `policy-service` only ever returns the **intersection** of requested and allowed scopes — attenuation, never escalation |
| Forged or replayed warrant | RS256-signed, short-lived (≤ 15 min), audience-scoped to the target tool, verifiable via JWKS with no network call |
| Tampered audit trail | `ledger-service` hash-chains every event (`prev_hash → hash`); altering any past row breaks every hash after it |

Full STRIDE-style threat model, multi-tenancy and AuthN/Z design live in the
project's planning document (see `docs/decisions/` for the ADRs captured
alongside the code).

## 🛠️ Tech stack

Java 21 (virtual threads) · Spring Boot 3.2 · SPIRE/SPIFFE · Open Policy Agent ·
OAuth2 JWT (RFC 8693) · Apache Kafka (KRaft) · PostgreSQL · Docker · Kubernetes/Helm
(reference manifests to follow) · OpenTelemetry/Prometheus/Grafana (reference to follow)

## 📐 What's deliberately out of scope for v1

This is a proof-of-concept, built to demonstrate the architecture end-to-end,
not a hardened production broker. Concretely:

- `attest-service` checks that a presented SVID is well-formed and in the right
  trust domain; it does **not** yet cryptographically verify an SVID against a
  live SPIRE Server's trust bundle. That is the first Day 8-30 item.
- `issuer-service` holds one signing key per process lifetime. Key rotation
  with overlapping validity windows is not yet built.
- `admin-service` is a REST API only; a browser UI over the same two calls
  (author policy, search the ledger) is Day 8-30 scope.
- The bundled demo Rego policy (`policy-service/src/main/resources/policies/default.rego`)
  has not been run through `opa test`/`opa eval` in this environment — no
  outbound path to fetch the OPA binary was available while this repository
  was built. Validate it locally with a real `opa` binary before trusting it
  beyond the bundled demo subject.

None of this is hidden in the code — every gap above has a matching comment at
the point it matters, so the honest state of the project is visible without
reading this file first.

## 📄 License

Apache 2.0 for this project specifically (see [`LICENSE`](LICENSE) in this
directory) — an open-core-friendly choice distinct from the rest of this
portfolio repository, which is MIT.
