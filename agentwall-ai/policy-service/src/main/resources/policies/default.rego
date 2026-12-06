package agentwall.authz

# Default (seed) policy for the AgentWall AI proof-of-concept.
#
# Grants only the intersection of (a) what the agent requested and
# (b) what this SPIFFE ID is allowed to call on the target tool — attenuation
# only, the broker never widens a request beyond what was asked for.

default_allowed_scopes := {
	"spiffe://agentwall.local/agent/demo-agent": {
		"demo-tool": ["read", "write"]
	}
}

allowed_for_subject_and_tool(subject, tool) = scopes {
	scopes := default_allowed_scopes[subject][tool]
}

granted_scopes = granted {
	allowed := allowed_for_subject_and_tool(input.subject_spiffe_id, input.target_tool)
	granted := [s | s := input.requested_scopes[_]; s == allowed[_]]
} else = [] {
	true
}

default allow = false

allow {
	count(granted_scopes) > 0
}

decision = {
	"allow": allow,
	"granted_scopes": granted_scopes,
	"policy_id": "default",
}
