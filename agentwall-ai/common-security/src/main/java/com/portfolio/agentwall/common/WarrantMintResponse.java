package com.portfolio.agentwall.common;

import java.time.Instant;

/** The signed warrant returned to the calling agent. */
public record WarrantMintResponse(String warrantJwt, Instant expiresAt) {}
