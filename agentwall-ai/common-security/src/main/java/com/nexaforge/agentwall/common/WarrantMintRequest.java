package com.nexaforge.agentwall.common;

import java.util.List;

/** Input to issuer-service's /v1/warrants: mint a signed warrant for an already-granted scope. */
public record WarrantMintRequest(
        String delegationId,
        String subjectSpiffeId,
        String targetTool,
        List<String> grantedScopes,
        long maxDurationSeconds,
        String policyId
) {}
