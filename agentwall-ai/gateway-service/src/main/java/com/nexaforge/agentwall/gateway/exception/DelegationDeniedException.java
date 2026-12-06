package com.nexaforge.agentwall.gateway.exception;

public class DelegationDeniedException extends RuntimeException {

    private final String reason;
    private final String policyId;

    public DelegationDeniedException(String reason, String policyId) {
        super("Delegation denied: " + reason);
        this.reason = reason;
        this.policyId = policyId;
    }

    public String getReason() { return reason; }
    public String getPolicyId() { return policyId; }
}
