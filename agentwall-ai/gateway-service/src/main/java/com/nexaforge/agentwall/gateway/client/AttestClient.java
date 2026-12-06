package com.nexaforge.agentwall.gateway.client;

import com.nexaforge.agentwall.gateway.config.DownstreamServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class AttestClient {

    private final RestClient restClient;

    public AttestClient(RestClient.Builder builder, DownstreamServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.attestUrl()).build();
    }

    public AttestResult attest(String subjectSvid) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> body = restClient.post()
                    .uri("/v1/attest")
                    .body(Map.of("subjectSvid", subjectSvid))
                    .retrieve()
                    .body(Map.class);
            return new AttestResult(true, (String) body.get("spiffeId"), null);
        } catch (RestClientResponseException e) {
            return new AttestResult(false, null, "attestation_failed:" + e.getStatusCode().value());
        }
    }

    public record AttestResult(boolean verified, String spiffeId, String reason) {}
}
