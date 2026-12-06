package com.nexaforge.agentwall.policy.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

/** A versioned Rego policy module, as pushed through PUT /v1/policies/{id}. */
@Entity
@Table(name = "policy_bundles")
public class PolicyBundle {

    @Id
    @Column(length = 128)
    private String id;

    @Lob
    @Column(nullable = false)
    private String regoSource;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false, length = 128)
    private String createdBy;

    @Column(nullable = false)
    private Instant createdAt;

    protected PolicyBundle() {}

    public static PolicyBundle create(String id, String regoSource, String createdBy) {
        PolicyBundle bundle = new PolicyBundle();
        bundle.id = id;
        bundle.regoSource = regoSource;
        bundle.version = 1;
        bundle.createdBy = createdBy;
        bundle.createdAt = Instant.now();
        return bundle;
    }

    public PolicyBundle nextVersion(String regoSource, String createdBy) {
        PolicyBundle bundle = new PolicyBundle();
        bundle.id = this.id;
        bundle.regoSource = regoSource;
        bundle.version = this.version + 1;
        bundle.createdBy = createdBy;
        bundle.createdAt = Instant.now();
        return bundle;
    }

    public String getId() { return id; }
    public String getRegoSource() { return regoSource; }
    public int getVersion() { return version; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
