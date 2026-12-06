package com.nexaforge.agentwall.common;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Generates and holds the RSA signing key issuer-service uses to mint
 * warrants, and exposes it as a JWKS document so downstream tools can verify
 * a warrant without ever calling back to AgentWall AI.
 *
 * <p>For the v1 proof-of-concept a single in-memory key pair is generated at
 * startup. The blueprint calls for rotating keys with overlapping validity;
 * that rotation (persisting retired public keys so in-flight tokens keep
 * verifying) is tracked for the Day 8-30 milestone and is intentionally not
 * built here.
 */
public class SigningKeyProvider {

    private final String keyId = "agentwall-" + UUID.randomUUID().toString().substring(0, 8);
    private final KeyPair keyPair;

    public SigningKeyProvider() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            this.keyPair = generator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("RSA not available on this JVM", e);
        }
    }

    public String keyId() {
        return keyId;
    }

    public RSAPrivateKey privateKey() {
        return (RSAPrivateKey) keyPair.getPrivate();
    }

    public RSAPublicKey publicKey() {
        return (RSAPublicKey) keyPair.getPublic();
    }

    /** Builds a standard RFC 7517 JWKS document exposing only the public key. */
    public Map<String, Object> jwks() {
        RSAPublicKey pub = publicKey();
        String n = Base64.getUrlEncoder().withoutPadding().encodeToString(pub.getModulus().toByteArray());
        String e = Base64.getUrlEncoder().withoutPadding().encodeToString(pub.getPublicExponent().toByteArray());
        return Map.of("keys", List.of(Map.of(
                "kty", "RSA",
                "use", "sig",
                "alg", "RS256",
                "kid", keyId,
                "n", n,
                "e", e
        )));
    }
}
