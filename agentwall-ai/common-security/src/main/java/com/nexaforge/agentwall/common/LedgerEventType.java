package com.nexaforge.agentwall.common;

/**
 * The event types written to the AgentWall AI ledger. Every delegation
 * passes through REQUEST and then exactly one of GRANT or DENY; USE and
 * REVOKE are recorded later in the warrant's lifecycle.
 */
public enum LedgerEventType {
    REQUEST,
    GRANT,
    DENY,
    USE,
    REVOKE
}
