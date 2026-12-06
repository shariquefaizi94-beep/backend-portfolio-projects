package com.nexaforge.agentwall.attest.service;

import com.nexaforge.agentwall.attest.config.TrustDomainProperties;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Resolves and verifies a caller's SPIFFE ID from the SVID it presents.
 *
 * <p><b>v1 proof-of-concept scope:</b> the subject presents its SVID as an
 * opaque {@code spiffe://<trust-domain>/<path>} string (forwarded, in a real
 * deployment, from the mTLS client certificate's SAN by the gateway's
 * sidecar). This service checks the string is well-formed and belongs to the
 * configured trust domain. Verifying the SVID's X.509 or JWT signature
 * against a live SPIRE Server's trust bundle — so a forged identity string
 * is actually rejected, not just malformed ones — is the real cryptographic
 * attestation step and is the first item of the Day 8-30 milestone; it is
 * intentionally not implemented here so that is never overstated.
 */
@Service
public class AttestationService {

    private static final Pattern SPIFFE_ID_PATTERN =
            Pattern.compile("^spiffe://(?<domain>[a-zA-Z0-9.-]+)(?<path>/[a-zA-Z0-9/_-]+)$");

    private final TrustDomainProperties trustDomain;

    public AttestationService(TrustDomainProperties trustDomain) {
        this.trustDomain = trustDomain;
    }

    public AttestationResult attest(String presentedSvid) {
        if (presentedSvid == null || presentedSvid.isBlank()) {
            return AttestationResult.rejected("missing_svid");
        }
        var matcher = SPIFFE_ID_PATTERN.matcher(presentedSvid.trim());
        if (!matcher.matches()) {
            return AttestationResult.rejected("malformed_spiffe_id");
        }
        String domain = matcher.group("domain");
        if (!domain.equals(trustDomain.trustDomain())) {
            return AttestationResult.rejected("untrusted_domain:" + domain);
        }
        return AttestationResult.verified(presentedSvid);
    }

    public record AttestationResult(boolean verified, String spiffeId, String reason) {
        static AttestationResult verified(String spiffeId) {
            return new AttestationResult(true, spiffeId, null);
        }
        static AttestationResult rejected(String reason) {
            return new AttestationResult(false, null, reason);
        }
    }
}
