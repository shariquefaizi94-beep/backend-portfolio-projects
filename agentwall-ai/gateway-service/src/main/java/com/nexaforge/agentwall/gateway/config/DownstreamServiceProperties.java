package com.nexaforge.agentwall.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Base URLs of the other AgentWall AI services the gateway calls internally. */
@ConfigurationProperties(prefix = "agentwall.services")
public record DownstreamServiceProperties(String attestUrl, String policyUrl,
                                           String issuerUrl, String ledgerUrl) {}
