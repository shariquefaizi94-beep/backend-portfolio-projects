package com.nexaforge.agentwall.ledger.controller;

import com.nexaforge.agentwall.common.LedgerEventType;
import com.nexaforge.agentwall.ledger.domain.LedgerEventEntity;
import com.nexaforge.agentwall.ledger.repository.LedgerEventRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@Tag(name = "Ledger", description = "Audit query over the hash-chained, append-only ledger")
public class LedgerController {

    private final LedgerEventRepository repository;

    public LedgerController(LedgerEventRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/v1/ledger")
    @Operation(summary = "Query the ledger by subject, tool and/or time range")
    public ResponseEntity<Page<LedgerEventResponse>> search(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String tool,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @PageableDefault(size = 50) Pageable pageable) {
        Page<LedgerEventEntity> page = repository.search(subject, tool, from, to, pageable);
        return ResponseEntity.ok(page.map(LedgerEventResponse::from));
    }

    record LedgerEventResponse(Long seq, LedgerEventType eventType, String delegationId,
                               String subjectSpiffeId, String targetTool, String policyId,
                               String prevHash, String hash, Instant eventTimestamp) {
        static LedgerEventResponse from(LedgerEventEntity e) {
            return new LedgerEventResponse(e.getSeq(), e.getEventType(), e.getDelegationId(),
                    e.getSubjectSpiffeId(), e.getTargetTool(), e.getPolicyId(),
                    e.getPrevHash(), e.getHash(), e.getEventTimestamp());
        }
    }
}
