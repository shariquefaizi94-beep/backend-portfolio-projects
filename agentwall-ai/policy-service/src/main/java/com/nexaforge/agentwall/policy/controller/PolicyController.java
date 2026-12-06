package com.nexaforge.agentwall.policy.controller;

import com.nexaforge.agentwall.common.PolicyEvaluationRequest;
import com.nexaforge.agentwall.common.PolicyEvaluationResult;
import com.nexaforge.agentwall.policy.domain.PolicyBundle;
import com.nexaforge.agentwall.policy.repository.PolicyBundleRepository;
import com.nexaforge.agentwall.policy.service.PolicyEvaluationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@Tag(name = "Policy", description = "Evaluates delegation requests against Rego policy, and lets admins author policy")
public class PolicyController {

    private final PolicyEvaluationService policyEvaluationService;
    private final PolicyBundleRepository policyBundleRepository;

    public PolicyController(PolicyEvaluationService policyEvaluationService,
                             PolicyBundleRepository policyBundleRepository) {
        this.policyEvaluationService = policyEvaluationService;
        this.policyBundleRepository = policyBundleRepository;
    }

    @GetMapping("/v1/policies")
    @Operation(summary = "List every known policy bundle")
    public ResponseEntity<List<PolicyBundleResponse>> listPolicies() {
        return ResponseEntity.ok(policyBundleRepository.findAll().stream()
                .map(PolicyBundleResponse::from)
                .toList());
    }

    @PostMapping("/v1/policy/evaluate")
    @Operation(summary = "Evaluate a delegation request and return the attenuated grant, if any")
    public ResponseEntity<PolicyEvaluationResult> evaluate(@Valid @RequestBody PolicyEvaluationRequest request) {
        return ResponseEntity.ok(policyEvaluationService.evaluate(request));
    }

    @PutMapping("/v1/policies/{id}")
    @Operation(summary = "Author (create or replace) a Rego policy bundle")
    public ResponseEntity<PolicyBundleResponse> putPolicy(@PathVariable String id,
                                                           @Valid @RequestBody PutPolicyRequest request) {
        PolicyBundle bundle = policyEvaluationService.putPolicy(id, request.regoSource(), request.createdBy());
        return ResponseEntity.ok(PolicyBundleResponse.from(bundle));
    }

    record PutPolicyRequest(@NotBlank String regoSource, @NotBlank String createdBy) {}

    record PolicyBundleResponse(String id, int version, String createdBy, Instant createdAt) {
        static PolicyBundleResponse from(PolicyBundle bundle) {
            return new PolicyBundleResponse(bundle.getId(), bundle.getVersion(),
                    bundle.getCreatedBy(), bundle.getCreatedAt());
        }
    }
}
