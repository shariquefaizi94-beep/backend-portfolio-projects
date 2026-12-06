package com.nexaforge.agentwall.ledger.kafka.consumer;

import com.nexaforge.agentwall.common.LedgerEventMessage;
import com.nexaforge.agentwall.ledger.service.LedgerChainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class LedgerEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LedgerEventConsumer.class);

    private final LedgerChainService chainService;

    public LedgerEventConsumer(LedgerChainService chainService) {
        this.chainService = chainService;
    }

    /**
     * concurrency is pinned to 1 in application.yml for this listener's
     * container factory: the hash chain has exactly one writer by design.
     */
    @KafkaListener(topics = "${kafka.topics.ledger-raw}", groupId = "ledger-service")
    public void onMessage(LedgerEventMessage message, Acknowledgment ack) {
        try {
            chainService.append(message);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to append ledger event for delegation {}", message.delegationId(), e);
            throw e;
        }
    }
}
