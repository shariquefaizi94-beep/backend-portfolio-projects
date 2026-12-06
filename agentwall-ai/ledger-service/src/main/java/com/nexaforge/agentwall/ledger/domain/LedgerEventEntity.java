package com.nexaforge.agentwall.ledger.domain;

import com.nexaforge.agentwall.common.LedgerEventType;
import jakarta.persistence.*;

import java.time.Instant;

/**
 * One row of the append-only, hash-chained ledger. {@code prevHash} is the
 * hash of the row immediately before it (by {@code seq}); {@code hash}
 * covers this row's own payload plus {@code prevHash}, so altering or
 * deleting any past row breaks every hash after it.
 */
@Entity
@Table(name = "ledger_events", indexes = {
        @Index(name = "idx_ledger_subject", columnList = "subjectSpiffeId"),
        @Index(name = "idx_ledger_tool", columnList = "targetTool"),
        @Index(name = "idx_ledger_timestamp", columnList = "eventTimestamp")
})
public class LedgerEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private LedgerEventType eventType;

    @Column(length = 128)
    private String delegationId;

    @Column(nullable = false, length = 256)
    private String subjectSpiffeId;

    @Column(length = 128)
    private String targetTool;

    @Column(length = 128)
    private String policyId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false, length = 64)
    private String prevHash;

    @Column(nullable = false, length = 64)
    private String hash;

    @Column(nullable = false)
    private Instant eventTimestamp;

    protected LedgerEventEntity() {}

    public static LedgerEventEntity create(LedgerEventType eventType, String delegationId,
                                            String subjectSpiffeId, String targetTool, String policyId,
                                            String payload, String prevHash, String hash, Instant eventTimestamp) {
        LedgerEventEntity event = new LedgerEventEntity();
        event.eventType = eventType;
        event.delegationId = delegationId;
        event.subjectSpiffeId = subjectSpiffeId;
        event.targetTool = targetTool;
        event.policyId = policyId;
        event.payload = payload;
        event.prevHash = prevHash;
        event.hash = hash;
        event.eventTimestamp = eventTimestamp;
        return event;
    }

    public Long getSeq() { return seq; }
    public LedgerEventType getEventType() { return eventType; }
    public String getDelegationId() { return delegationId; }
    public String getSubjectSpiffeId() { return subjectSpiffeId; }
    public String getTargetTool() { return targetTool; }
    public String getPolicyId() { return policyId; }
    public String getPayload() { return payload; }
    public String getPrevHash() { return prevHash; }
    public String getHash() { return hash; }
    public Instant getEventTimestamp() { return eventTimestamp; }
}
