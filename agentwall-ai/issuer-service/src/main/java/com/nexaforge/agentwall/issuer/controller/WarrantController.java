package com.nexaforge.agentwall.issuer.controller;

import com.nexaforge.agentwall.common.SigningKeyProvider;
import com.nexaforge.agentwall.common.WarrantMintRequest;
import com.nexaforge.agentwall.common.WarrantMintResponse;
import com.nexaforge.agentwall.issuer.service.WarrantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Tag(name = "Warrants", description = "Mints and publishes the signing keys for AgentWall AI warrants")
public class WarrantController {

    private final WarrantService warrantService;
    private final SigningKeyProvider signingKeyProvider;

    public WarrantController(WarrantService warrantService, SigningKeyProvider signingKeyProvider) {
        this.warrantService = warrantService;
        this.signingKeyProvider = signingKeyProvider;
    }

    @PostMapping("/v1/warrants")
    @Operation(summary = "Mint a signed warrant for an already-granted scope")
    public ResponseEntity<WarrantMintResponse> mint(@Valid @RequestBody WarrantMintRequest request) {
        return ResponseEntity.ok(warrantService.mint(request));
    }

    @GetMapping("/.well-known/jwks.json")
    @Operation(summary = "Public keys for downstream, zero-call-back verification of a warrant")
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok(signingKeyProvider.jwks());
    }
}
