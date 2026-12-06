package com.nexaforge.agentwall.gateway.client;

import com.nexaforge.agentwall.common.WarrantMintRequest;
import com.nexaforge.agentwall.common.WarrantMintResponse;
import com.nexaforge.agentwall.gateway.config.DownstreamServiceProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class IssuerClient {

    private final RestClient restClient;

    public IssuerClient(RestClient.Builder builder, DownstreamServiceProperties properties) {
        this.restClient = builder.baseUrl(properties.issuerUrl()).build();
    }

    public WarrantMintResponse mint(WarrantMintRequest request) {
        return restClient.post()
                .uri("/v1/warrants")
                .body(request)
                .retrieve()
                .body(WarrantMintResponse.class);
    }

    public Map<String, Object> jwks() {
        return restClient.get()
                .uri("/.well-known/jwks.json")
                .retrieve()
                .body(Map.class);
    }
}
