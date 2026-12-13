package com.portfolio.agentwall.admin.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "agentwall.services")
public record AdminDownstreamProperties(String policyUrl, String ledgerUrl, String gatewayUrl) {}
