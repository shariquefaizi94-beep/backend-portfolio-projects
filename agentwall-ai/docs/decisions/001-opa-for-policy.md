# ADR 001: Open Policy Agent for the policy engine, not a bespoke rules DSL

## Status
Accepted

## Context
Every delegation request needs a decision: given this SPIFFE ID, this target tool,
and these requested scopes, what — if anything — should be granted? That decision
needs to be auditable, versionable, and ideally understood by a security team that
has never seen this codebase before.

## Decision
`policy-service` embeds no policy logic of its own. It pushes Rego source into a
real Open Policy Agent instance via OPA's own policy API, and queries OPA's data
API for the decision. `policy-service`'s own job is narrow: own the HTTP contract
(`POST /v1/policy/evaluate`, `PUT /v1/policies/{id}`), persist policy bundle
metadata, and translate OPA's response into the shared `PolicyEvaluationResult`
type the rest of AgentWall AI depends on.

## Consequences
- Policy authors write Rego, not a project-specific DSL — a large, existing talent
  pool and tooling ecosystem (`opa test`, `opa eval`, the VS Code extension) comes
  for free.
- AgentWall AI never has to defend the correctness of its own policy evaluator;
  that correctness burden sits with OPA, a CNCF-graduated project.
- The seed policy bundled at `policy-service/src/main/resources/policies/default.rego`
  is a hand-authored reference for the demo subject only
  (`spiffe://agentwall.local/agent/demo-agent` → `demo-tool`). It has not yet been
  run through `opa test`/`opa eval` in this environment (no outbound network path
  to fetch the OPA binary was available while this repository was built) — treat
  it as a documented starting point to validate locally, not as a policy that has
  already been proven correct.
