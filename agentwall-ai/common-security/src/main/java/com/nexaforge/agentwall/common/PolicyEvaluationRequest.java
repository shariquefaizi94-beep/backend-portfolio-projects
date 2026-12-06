package com.nexaforge.agentwall.common;

import java.util.List;

/** Input to policy-service's /v1/policy/evaluate, and to the OPA query it wraps. */
public record PolicyEvaluationRequest(
        String subjectSpiffeId,
        String targetTool,
        List<String> requestedScopes,
        long requestedDurationSeconds
) {}
