package com.nexaforge.agentwall.gateway.client;

import com.nexaforge.agentwall.gateway.config.DownstreamServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

@Component
public class LedgerClient {

    private final RestClient restClient;

    public LedgerClient(RestClient.Builder builder, DownstreamServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.ledgerUrl()).build();
    }

    public Map<String, Object> search(String subject, String tool, Instant from, Instant to, int page, int size) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ledger")
                        .queryParamIfPresent("subject", java.util.Optional.ofNullable(subject))
                        .queryParamIfPresent("tool", java.util.Optional.ofNullable(tool))
                        .queryParamIfPresent("from", java.util.Optional.ofNullable(from))
                        .queryParamIfPresent("to", java.util.Optional.ofNullable(to))
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .body(Map.class);
    }
}
