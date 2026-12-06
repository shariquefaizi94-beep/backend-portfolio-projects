package com.nexaforge.agentwall.common;

import java.time.Instant;
import java.util.Map;

/**
 * The raw (not-yet-hash-chained) ledger event published by any service that
 * makes a delegation decision or observes a warrant being used or revoked.
 * ledger-service is the single consumer that assigns {@code seq} and the
 * {@code prevHash -> hash} chain, so this message intentionally carries
 * neither field.
 */
public record LedgerEventMessage(
        LedgerEventType eventType,
        String delegationId,
        String subjectSpiffeId,
        String targetTool,
        String policyId,
        Instant timestamp,
        Map<String, Object> payload
) {
    public static LedgerEventMessage of(LedgerEventType type, String delegationId,
                                         String subjectSpiffeId, String targetTool,
                                         String policyId, Map<String, Object> payload) {
        return new LedgerEventMessage(type, delegationId, subjectSpiffeId, targetTool,
                policyId, Instant.now(), payload);
    }
}
