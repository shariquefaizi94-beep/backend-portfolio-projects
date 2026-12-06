package com.nexaforge.agentwall.gateway.client;

import com.nexaforge.agentwall.common.LedgerEventMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Publishes every delegation decision onto the raw topic ledger-service hash-chains and indexes. */
@Component
public class LedgerEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LedgerEventPublisher.class);

    private final KafkaTemplate<String, LedgerEventMessage> kafkaTemplate;
    private final String ledgerRawTopic;

    public LedgerEventPublisher(KafkaTemplate<String, LedgerEventMessage> kafkaTemplate,
                                 @Value("${kafka.topics.ledger-raw}") String ledgerRawTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.ledgerRawTopic = ledgerRawTopic;
    }

    public void publish(LedgerEventMessage message) {
        kafkaTemplate.send(ledgerRawTopic, message.subjectSpiffeId(), message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish ledger event type={} delegation={}",
                                message.eventType(), message.delegationId(), ex);
                    }
                });
    }
}
