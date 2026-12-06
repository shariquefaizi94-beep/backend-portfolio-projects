package com.nexaforge.agentwall.gateway.exception;

public class DelegationNotFoundException extends RuntimeException {
    public DelegationNotFoundException(String id) {
        super("No delegation found with id " + id);
    }
}
