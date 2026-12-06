package com.nexaforge.agentwall.common;

import java.util.List;

/**
 * Output of a policy evaluation. {@code grantedScopes} is always a subset of
 * (never wider than) the scopes that were requested — attenuation only,
 * never escalation.
 */
public record PolicyEvaluationResult(
        boolean allow,
        List<String> grantedScopes,
        String policyId,
        String reason
) {
    public static PolicyEvaluationResult deny(String policyId, String reason) {
        return new PolicyEvaluationResult(false, List.of(), policyId, reason);
    }

    public static PolicyEvaluationResult grant(List<String> grantedScopes, String policyId) {
        return new PolicyEvaluationResult(true, grantedScopes, policyId, null);
    }
}
