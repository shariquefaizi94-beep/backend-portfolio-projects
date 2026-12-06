package com.nexaforge.agentwall.attest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The SPIFFE trust domain this deployment of AgentWall AI attests workloads for. */
@ConfigurationProperties(prefix = "agentwall.attest")
public record TrustDomainProperties(String trustDomain) {
    public TrustDomainProperties {
        if (trustDomain == null || trustDomain.isBlank()) {
            trustDomain = "agentwall.local";
        }
    }
}
