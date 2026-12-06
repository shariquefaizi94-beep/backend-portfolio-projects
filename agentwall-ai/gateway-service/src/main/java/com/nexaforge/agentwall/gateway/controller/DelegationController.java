package com.nexaforge.agentwall.gateway.controller;

import com.nexaforge.agentwall.gateway.client.IssuerClient;
import com.nexaforge.agentwall.gateway.client.LedgerClient;
import com.nexaforge.agentwall.gateway.client.PolicyClient;
import com.nexaforge.agentwall.gateway.domain.Delegation;
import com.nexaforge.agentwall.gateway.exception.DelegationDeniedException;
import com.nexaforge.agentwall.gateway.service.DelegationService;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * The public AgentWall AI API surface: this is the only service an agent or
 * admin tool ever calls directly. Everything else — attest-service,
 * policy-service, issuer-service, ledger-service — sits behind it.
 */
@RestController
@RequestMapping("/v1")
@Tag(name = "Delegations", description = "Request, revoke and audit scoped agent-to-tool delegations")
public class DelegationController {

    private final DelegationService delegationService;
    private final IssuerClient issuerClient;
    private final LedgerClient ledgerClient;
    private final PolicyClient policyClient;

    public DelegationController(DelegationService delegationService, IssuerClient issuerClient,
                                 LedgerClient ledgerClient, PolicyClient policyClient) {
        this.delegationService = delegationService;
        this.issuerClient = issuerClient;
        this.ledgerClient = ledgerClient;
        this.policyClient = policyClient;
    }

    @PostMapping("/delegations")
    @Operation(summary = "Request a scoped warrant for an agent-to-tool call")
    public ResponseEntity<?> createDelegation(@Valid @RequestBody DelegationRequest request) {
        try {
            DelegationService.DelegationResult result = delegationService.requestDelegation(
                    request.subjectSvid(), request.targetTool(), request.scopes(), request.maxDurationS());
            return ResponseEntity.ok(new DelegationResponse(
                    result.warrant().warrantJwt(), result.warrant().expiresAt(), result.delegation().getGrantedScopes()));
        } catch (DelegationDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("reason", e.getReason(), "policy_id",
                            e.getPolicyId() == null ? "" : e.getPolicyId()));
        }
    }

    @PostMapping("/delegations/{id}/revoke")
    @Operation(summary = "Revoke a delegation")
    public ResponseEntity<Void> revoke(@PathVariable String id) {
        delegationService.revoke(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/ledger")
    @Operation(summary = "Audit query over every request/grant/deny/use/revoke event")
    public ResponseEntity<Map<String, Object>> ledger(@RequestParam(required = false) String subject,
                                                       @RequestParam(required = false) String tool,
                                                       @RequestParam(required = false) Instant from,
                                                       @RequestParam(required = false) Instant to,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ledgerClient.search(subject, tool, from, to, page, size));
    }

    @GetMapping("/.well-known/jwks.json")
    @Operation(summary = "Public keys for downstream, zero-call-back verification of a warrant")
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok(issuerClient.jwks());
    }

    @PutMapping("/policies/{id}")
    @Operation(summary = "Admin: author (create or replace) a Rego policy")
    public ResponseEntity<Object> putPolicy(@PathVariable String id, @RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(policyClient.putPolicy(id, request));
    }

    // Field names match the published API contract exactly (snake_case on the wire).
    record DelegationRequest(@JsonProperty("subject_svid") @NotBlank String subjectSvid,
                              @JsonProperty("target_tool") @NotBlank String targetTool,
                              @JsonProperty("scopes") @NotEmpty List<String> scopes,
                              @JsonProperty("max_duration_s") @Positive long maxDurationS) {}

    record DelegationResponse(@JsonProperty("warrant_jwt") String warrantJwt,
                              @JsonProperty("expires_at") Instant expiresAt,
                              @JsonProperty("granted_scopes") List<String> grantedScopes) {}
}
