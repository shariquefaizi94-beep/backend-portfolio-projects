package com.nexaforge.agentwall.attest.controller;

import com.nexaforge.agentwall.attest.service.AttestationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/attest")
@Tag(name = "Attestation", description = "Workload attestation — resolves a caller's SPIFFE ID from its presented SVID")
public class AttestController {

    private final AttestationService attestationService;

    public AttestController(AttestationService attestationService) {
        this.attestationService = attestationService;
    }

    @PostMapping
    @Operation(summary = "Attest a presented SVID and resolve its SPIFFE ID")
    public ResponseEntity<AttestResponse> attest(@RequestBody AttestRequest request) {
        AttestationService.AttestationResult result = attestationService.attest(request.subjectSvid());
        if (!result.verified()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new AttestResponse(false, null, result.reason()));
        }
        return ResponseEntity.ok(new AttestResponse(true, result.spiffeId(), null));
    }

    record AttestRequest(@NotBlank String subjectSvid) {}

    record AttestResponse(boolean verified, String spiffeId, String reason) {}
}
