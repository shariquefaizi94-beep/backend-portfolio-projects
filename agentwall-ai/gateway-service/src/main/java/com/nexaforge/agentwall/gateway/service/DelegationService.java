package com.nexaforge.agentwall.gateway.service;

import com.nexaforge.agentwall.common.*;
import com.nexaforge.agentwall.gateway.client.AttestClient;
import com.nexaforge.agentwall.gateway.client.IssuerClient;
import com.nexaforge.agentwall.gateway.client.LedgerEventPublisher;
import com.nexaforge.agentwall.gateway.client.PolicyClient;
import com.nexaforge.agentwall.gateway.domain.Delegation;
import com.nexaforge.agentwall.gateway.exception.DelegationDeniedException;
import com.nexaforge.agentwall.gateway.exception.DelegationNotFoundException;
import com.nexaforge.agentwall.gateway.repository.DelegationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Orchestrates the whole lifecycle of one delegation request: attest the
 * caller, evaluate policy, mint the warrant if granted, and emit a ledger
 * event at every step. This is the only component in AgentWall AI that an
 * agent talks to directly.
 */
@Service
public class DelegationService {

    private static final Logger log = LoggerFactory.getLogger(DelegationService.class);

    private final AttestClient attestClient;
    private final PolicyClient policyClient;
    private final IssuerClient issuerClient;
    private final LedgerEventPublisher ledgerEventPublisher;
    private final DelegationRepository delegationRepository;

    public DelegationService(AttestClient attestClient, PolicyClient policyClient, IssuerClient issuerClient,
                              LedgerEventPublisher ledgerEventPublisher, DelegationRepository delegationRepository) {
        this.attestClient = attestClient;
        this.policyClient = policyClient;
        this.issuerClient = issuerClient;
        this.ledgerEventPublisher = ledgerEventPublisher;
        this.delegationRepository = delegationRepository;
    }

    @Transactional
    public DelegationResult requestDelegation(String subjectSvid, String targetTool,
                                               List<String> requestedScopes, long maxDurationSeconds) {
        String pendingId = UUID.randomUUID().toString();

        ledgerEventPublisher.publish(LedgerEventMessage.of(LedgerEventType.REQUEST, pendingId,
                subjectSvid, targetTool, null,
                Map.of("requested_scopes", requestedScopes, "requested_duration_s", maxDurationSeconds)));

        AttestClient.AttestResult attestResult = attestClient.attest(subjectSvid);
        if (!attestResult.verified()) {
            ledgerEventPublisher.publish(LedgerEventMessage.of(LedgerEventType.DENY, pendingId,
                    subjectSvid, targetTool, null, Map.of("reason", attestResult.reason())));
            throw new DelegationDeniedException(attestResult.reason(), null);
        }
        String subjectSpiffeId = attestResult.spiffeId();

        PolicyEvaluationResult policyResult = policyClient.evaluate(new PolicyEvaluationRequest(
                subjectSpiffeId, targetTool, requestedScopes, maxDurationSeconds));

        if (!policyResult.allow()) {
            ledgerEventPublisher.publish(LedgerEventMessage.of(LedgerEventType.DENY, pendingId,
                    subjectSpiffeId, targetTool, policyResult.policyId(),
                    Map.of("reason", policyResult.reason())));
            throw new DelegationDeniedException(policyResult.reason(), policyResult.policyId());
        }

        WarrantMintResponse warrant = issuerClient.mint(new WarrantMintRequest(
                pendingId, subjectSpiffeId, targetTool, policyResult.grantedScopes(),
                maxDurationSeconds, policyResult.policyId()));

        Delegation delegation = Delegation.create(subjectSpiffeId, targetTool, requestedScopes,
                policyResult.grantedScopes(), policyResult.policyId(), warrant.expiresAt());
        delegationRepository.save(delegation);

        ledgerEventPublisher.publish(LedgerEventMessage.of(LedgerEventType.GRANT, delegation.getId(),
                subjectSpiffeId, targetTool, policyResult.policyId(),
                Map.of("granted_scopes", policyResult.grantedScopes(), "expires_at", warrant.expiresAt().toString())));

        log.info("Granted delegation {} to {} for tool {} with scopes {}",
                delegation.getId(), subjectSpiffeId, targetTool, policyResult.grantedScopes());

        return new DelegationResult(delegation, warrant);
    }

    @Transactional
    public Delegation revoke(String delegationId) {
        Delegation delegation = delegationRepository.findById(delegationId)
                .orElseThrow(() -> new DelegationNotFoundException(delegationId));
        delegation.revoke();
        delegationRepository.save(delegation);

        ledgerEventPublisher.publish(LedgerEventMessage.of(LedgerEventType.REVOKE, delegation.getId(),
                delegation.getSubjectSpiffeId(), delegation.getTargetTool(), delegation.getPolicyId(),
                Map.of("revoked_at", delegation.getRevokedAt().toString())));

        return delegation;
    }

    public record DelegationResult(Delegation delegation, WarrantMintResponse warrant) {}
}
