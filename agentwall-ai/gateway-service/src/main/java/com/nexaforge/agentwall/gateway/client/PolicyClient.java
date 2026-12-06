package com.nexaforge.agentwall.gateway.client;

import com.nexaforge.agentwall.common.PolicyEvaluationRequest;
import com.nexaforge.agentwall.common.PolicyEvaluationResult;
import com.nexaforge.agentwall.gateway.config.DownstreamServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PolicyClient {

    private final RestClient restClient;

    public PolicyClient(RestClient.Builder builder, DownstreamServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.policyUrl()).build();
    }

    public PolicyEvaluationResult evaluate(PolicyEvaluationRequest request) {
        return restClient.post()
                .uri("/v1/policy/evaluate")
                .body(request)
                .retrieve()
                .body(PolicyEvaluationResult.class);
    }

    /** Forwards an admin policy-authoring request as-is; used by PUT /v1/policies/{id}. */
    public Object putPolicy(String id, Object request) {
        return restClient.put()
                .uri("/v1/policies/{id}", id)
                .body(request)
                .retrieve()
                .body(Object.class);
    }
}
