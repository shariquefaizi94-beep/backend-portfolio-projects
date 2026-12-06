package com.nexaforge.agentwall.issuer.service;

import com.nexaforge.agentwall.common.SigningKeyProvider;
import com.nexaforge.agentwall.common.WarrantMintRequest;
import com.nexaforge.agentwall.common.WarrantMintResponse;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Mints the OAuth2 JWT "warrant" for an already-granted scope. issuer-service
 * never makes the grant/deny decision itself — it only signs what
 * policy-service already approved, via the gateway.
 */
@Service
public class WarrantService {

    /** Hard ceiling regardless of what a caller requests — matches the v1 PRD. */
    private static final long MAX_DURATION_SECONDS = 900;

    private final SigningKeyProvider signingKeyProvider;

    public WarrantService(SigningKeyProvider signingKeyProvider) {
        this.signingKeyProvider = signingKeyProvider;
    }

    public WarrantMintResponse mint(WarrantMintRequest request) {
        long durationSeconds = Math.min(request.maxDurationSeconds(), MAX_DURATION_SECONDS);
        Instant now = Instant.now();
        Instant expiresAt = now.plus(durationSeconds, ChronoUnit.SECONDS);

        String warrantJwt = Jwts.builder()
                .header().keyId(signingKeyProvider.keyId()).and()
                .id(UUID.randomUUID().toString())
                .subject(request.subjectSpiffeId())
                .audience().add(request.targetTool()).and()
                .claim("scope", String.join(" ", request.grantedScopes()))
                .claim("delegation_id", request.delegationId())
                .claim("policy_id", request.policyId())
                .issuer("agentwall-ai")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKeyProvider.privateKey())
                .compact();

        return new WarrantMintResponse(warrantJwt, expiresAt);
    }
}
