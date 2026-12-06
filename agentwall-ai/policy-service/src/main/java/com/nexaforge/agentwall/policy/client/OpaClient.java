package com.nexaforge.agentwall.policy.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Thin client over Open Policy Agent's HTTP API. AgentWall AI never
 * re-implements policy evaluation — it pushes Rego source into OPA's policy
 * API and queries OPA's data API for a decision, exactly as OPA is designed
 * to be used.
 */
@Component
public class OpaClient {

    private static final Logger log = LoggerFactory.getLogger(OpaClient.class);

    private final RestClient restClient;
    private final String opaBaseUrl;

    public OpaClient(RestClient.Builder builder, @Value("${agentwall.opa.base-url}") String opaBaseUrl) {
        this.opaBaseUrl = opaBaseUrl;
        this.restClient = builder.baseUrl(opaBaseUrl).build();
    }

    /** Pushes (or replaces) a Rego module at the given policy id. */
    public void putPolicy(String policyId, String regoSource) {
        restClient.put()
                .uri("/v1/policies/{id}", policyId)
                .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
                .body(regoSource)
                .retrieve()
                .toBodilessEntity();
        log.info("Pushed policy '{}' to OPA at {}", policyId, opaBaseUrl);
    }

    /** Evaluates {@code data.agentwall.authz.decision} against the given input. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> evaluate(Map<String, Object> input) {
        Map<String, Object> response = restClient.post()
                .uri("/v1/data/agentwall/authz/decision")
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(Map.of("input", input))
                .retrieve()
                .body(Map.class);
        if (response == null || !(response.get("result") instanceof Map<?, ?> result)) {
            return Map.of("allow", false, "granted_scopes", java.util.List.of());
        }
        return (Map<String, Object>) result;
    }
}
