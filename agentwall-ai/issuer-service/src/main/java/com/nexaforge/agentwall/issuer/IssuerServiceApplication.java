package com.nexaforge.agentwall.issuer;

import com.nexaforge.agentwall.common.SigningKeyProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class IssuerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(IssuerServiceApplication.class, args);
    }

    /**
     * One signing key for the process lifetime. Real key rotation — publishing
     * the previous public key in the JWKS alongside the new one until every
     * warrant it signed has expired — is a Day 8-30 item; see the README.
     */
    @Bean
    SigningKeyProvider signingKeyProvider() {
        return new SigningKeyProvider();
    }
}
