package com.nexaforge.agentwall.policy.service;

import com.nexaforge.agentwall.common.PolicyEvaluationRequest;
import com.nexaforge.agentwall.common.PolicyEvaluationResult;
import com.nexaforge.agentwall.policy.client.OpaClient;
import com.nexaforge.agentwall.policy.domain.PolicyBundle;
import com.nexaforge.agentwall.policy.repository.PolicyBundleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PolicyEvaluationService {

    private static final Logger log = LoggerFactory.getLogger(PolicyEvaluationService.class);
    private static final String DEFAULT_POLICY_ID = "default";

    private final OpaClient opaClient;
    private final PolicyBundleRepository repository;

    public PolicyEvaluationService(OpaClient opaClient, PolicyBundleRepository repository) {
        this.opaClient = opaClient;
        this.repository = repository;
    }

    /** Loads the seed Rego policy into OPA and records it, once, at startup. */
    @Transactional
    public void seedDefaultPolicyIfAbsent() {
        if (repository.existsById(DEFAULT_POLICY_ID)) {
            return;
        }
        try {
            String rego = new ClassPathResource("policies/default.rego")
                    .getContentAsString(StandardCharsets.UTF_8);
            opaClient.putPolicy(DEFAULT_POLICY_ID, rego);
            repository.save(PolicyBundle.create(DEFAULT_POLICY_ID, rego, "system"));
            log.info("Seeded default OPA policy");
        } catch (IOException e) {
            throw new IllegalStateException("Could not read bundled default.rego", e);
        }
    }

    @SuppressWarnings("unchecked")
    public PolicyEvaluationResult evaluate(PolicyEvaluationRequest request) {
        Map<String, Object> input = Map.of(
                "subject_spiffe_id", request.subjectSpiffeId(),
                "target_tool", request.targetTool(),
                "requested_scopes", request.requestedScopes(),
                "requested_duration_s", request.requestedDurationSeconds()
        );
        Map<String, Object> result = opaClient.evaluate(input);
        boolean allow = Boolean.TRUE.equals(result.get("allow"));
        List<String> grantedScopes = (List<String>) result.getOrDefault("granted_scopes", List.of());
        String policyId = (String) result.getOrDefault("policy_id", DEFAULT_POLICY_ID);

        if (!allow || grantedScopes.isEmpty()) {
            return PolicyEvaluationResult.deny(policyId, "no_matching_grant");
        }
        return PolicyEvaluationResult.grant(grantedScopes, policyId);
    }

    @Transactional
    public PolicyBundle putPolicy(String id, String regoSource, String createdBy) {
        opaClient.putPolicy(id, regoSource);
        Optional<PolicyBundle> existing = repository.findById(id);
        PolicyBundle saved = existing
                .map(bundle -> bundle.nextVersion(regoSource, createdBy))
                .orElseGet(() -> PolicyBundle.create(id, regoSource, createdBy));
        return repository.save(saved);
    }
}
