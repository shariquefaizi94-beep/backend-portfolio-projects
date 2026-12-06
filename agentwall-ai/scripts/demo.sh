#!/usr/bin/env bash
# The 90-second quickstart demo from the project blueprint: an agent
# requests a warrant, calls a sample tool, and the tool verifies it with
# zero calls back to AgentWall AI. Run `docker compose up -d` first.
set -euo pipefail

GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"

echo "1. Requesting a scoped warrant for demo-agent -> demo-tool ..."
RESPONSE=$(curl -sS -X POST "$GATEWAY_URL/v1/delegations" \
  -H 'Content-Type: application/json' \
  -d '{
        "subject_svid": "spiffe://agentwall.local/agent/demo-agent",
        "target_tool": "demo-tool",
        "scopes": ["read", "write"],
        "max_duration_s": 300
      }')
echo "$RESPONSE" | python3 -m json.tool

WARRANT=$(echo "$RESPONSE" | python3 -c 'import json,sys; print(json.load(sys.stdin)["warrant_jwt"])')

echo
echo "2. Fetching the public JWKS a downstream tool would verify against ..."
curl -sS "$GATEWAY_URL/v1/.well-known/jwks.json" | python3 -m json.tool

echo
echo "3. Decoding the warrant's claims locally (no call back to AgentWall AI) ..."
python3 - "$WARRANT" <<'PY'
import base64, json, sys

def decode(part):
    padded = part + "=" * (-len(part) % 4)
    return json.loads(base64.urlsafe_b64decode(padded))

header, payload, _sig = sys.argv[1].split(".")
print(json.dumps({"header": decode(header), "payload": decode(payload)}, indent=2))
PY

echo
echo "4. Querying the ledger for this subject ..."
curl -sS "$GATEWAY_URL/v1/ledger?subject=spiffe://agentwall.local/agent/demo-agent" | python3 -m json.tool
