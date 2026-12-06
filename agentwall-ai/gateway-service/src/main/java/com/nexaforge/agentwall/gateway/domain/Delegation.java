package com.nexaforge.agentwall.gateway.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The gateway's own record of a delegation: what was requested, what was granted, and its lifecycle. */
@Entity
@Table(name = "delegations", indexes = {
        @Index(name = "idx_delegation_subject", columnList = "subjectSpiffeId")
})
public class Delegation {

    @Id
    private String id;

    @Column(nullable = false, length = 256)
    private String subjectSpiffeId;

    @Column(nullable = false, length = 128)
    private String targetTool;

    @ElementCollection
    @CollectionTable(name = "delegation_requested_scopes", joinColumns = @JoinColumn(name = "delegation_id"))
    @Column(name = "scope")
    private List<String> requestedScopes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "delegation_granted_scopes", joinColumns = @JoinColumn(name = "delegation_id"))
    @Column(name = "scope")
    private List<String> grantedScopes = new ArrayList<>();

    @Column(length = 128)
    private String policyId;

    @Column(nullable = false)
    private Instant issuedAt;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;

    protected Delegation() {}

    public static Delegation create(String subjectSpiffeId, String targetTool, List<String> requestedScopes,
                                     List<String> grantedScopes, String policyId, Instant expiresAt) {
        Delegation delegation = new Delegation();
        delegation.id = "DLG-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        delegation.subjectSpiffeId = subjectSpiffeId;
        delegation.targetTool = targetTool;
        delegation.requestedScopes = requestedScopes;
        delegation.grantedScopes = grantedScopes;
        delegation.policyId = policyId;
        delegation.issuedAt = Instant.now();
        delegation.expiresAt = expiresAt;
        return delegation;
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getSubjectSpiffeId() { return subjectSpiffeId; }
    public String getTargetTool() { return targetTool; }
    public List<String> getRequestedScopes() { return List.copyOf(requestedScopes); }
    public List<String> getGrantedScopes() { return List.copyOf(grantedScopes); }
    public String getPolicyId() { return policyId; }
    public Instant getIssuedAt() { return issuedAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
