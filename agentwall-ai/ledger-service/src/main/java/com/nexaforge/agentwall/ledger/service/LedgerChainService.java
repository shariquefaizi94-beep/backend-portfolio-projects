package com.nexaforge.agentwall.ledger.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexaforge.agentwall.common.LedgerEventMessage;
import com.nexaforge.agentwall.ledger.domain.LedgerEventEntity;
import com.nexaforge.agentwall.ledger.repository.LedgerEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Appends one raw ledger event to the hash-chained, append-only table.
 *
 * <p>Must run with a single logical writer (the Kafka consumer group below
 * runs with concurrency 1) so that "read the last hash, then insert the next
 * row" can never race with itself and silently fork the chain.
 */
@Service
public class LedgerChainService {

    private static final Logger log = LoggerFactory.getLogger(LedgerChainService.class);
    private static final String GENESIS_HASH = "0".repeat(64);

    private final LedgerEventRepository repository;
    private final ObjectMapper objectMapper;

    public LedgerChainService(LedgerEventRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public LedgerEventEntity append(LedgerEventMessage message) {
        LedgerEventEntity last = repository.findTopByOrderBySeqDesc();
        String prevHash = last == null ? GENESIS_HASH : last.getHash();

        String payloadJson = writePayload(message);
        String hash = sha256Hex(prevHash + payloadJson);

        LedgerEventEntity event = LedgerEventEntity.create(
                message.eventType(), message.delegationId(), message.subjectSpiffeId(),
                message.targetTool(), message.policyId(), payloadJson, prevHash, hash,
                message.timestamp());

        LedgerEventEntity saved = repository.save(event);
        log.debug("Appended ledger event seq={} type={} subject={}",
                saved.getSeq(), saved.getEventType(), saved.getSubjectSpiffeId());
        return saved;
    }

    private String writePayload(LedgerEventMessage message) {
        try {
            return objectMapper.writeValueAsString(message.payload());
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize ledger event payload", e);
        }
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available on this JVM", e);
        }
    }
}
