package com.nexaforge.agentwall.admin.controller;

import com.nexaforge.agentwall.admin.client.AdminDownstreamProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Minimal v1 admin surface: policy authoring and ledger search, as plain
 * REST so it is scriptable from day one. A browser UI over the same two
 * downstream calls is Day 8-30 scope (see the repository README) — this is
 * intentionally the API only, not a placeholder that pretends to be more.
 */
@RestController
@RequestMapping("/v1/admin")
@Tag(name = "Admin", description = "Policy authoring and ledger search")
public class AdminController {

    private final RestClient policyClient;
    private final RestClient ledgerClient;

    public AdminController(RestClient.Builder builder, AdminDownstreamProperties properties) {
        this.policyClient = builder.baseUrl(properties.policyUrl()).build();
        this.ledgerClient = builder.baseUrl(properties.ledgerUrl()).build();
    }

    @GetMapping("/policies")
    @Operation(summary = "List every known policy bundle")
    @SuppressWarnings("unchecked")
    public ResponseEntity<List<Object>> listPolicies() {
        List<Object> body = policyClient.get().uri("/v1/policies").retrieve().body(List.class);
        return ResponseEntity.ok(body);
    }

    @PutMapping("/policies/{id}")
    @Operation(summary = "Author (create or replace) a Rego policy")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Object> putPolicy(@PathVariable String id, @RequestBody Map<String, Object> request) {
        Object body = policyClient.put().uri("/v1/policies/{id}", id).body(request).retrieve().body(Object.class);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/ledger")
    @Operation(summary = "Search the ledger")
    @SuppressWarnings("unchecked")
    public ResponseEntity<Map<String, Object>> ledger(@RequestParam(required = false) String subject,
                                                       @RequestParam(required = false) String tool) {
        Map<String, Object> body = ledgerClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ledger")
                        .queryParamIfPresent("subject", java.util.Optional.ofNullable(subject))
                        .queryParamIfPresent("tool", java.util.Optional.ofNullable(tool))
                        .build())
                .retrieve()
                .body(Map.class);
        return ResponseEntity.ok(body);
    }
}
