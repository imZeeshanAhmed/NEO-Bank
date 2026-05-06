package com.infosys.neobank.controller;

import com.infosys.neobank.dto.KycRequest;
import com.infosys.neobank.dto.KycResponse;
import com.infosys.neobank.service.KycService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kyc")
public class KycController {

    private final KycService kycService;

    public KycController(KycService kycService) {
        this.kycService = kycService;
    }

    @PostMapping
    public ResponseEntity<KycResponse> submitKyc(Authentication authentication, @RequestBody KycRequest request) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(kycService.submitKyc(userId, request));
    }

    @GetMapping
    public ResponseEntity<KycResponse> getKycStatus(Authentication authentication) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(kycService.getKycStatus(userId));
    }

    private Long extractUserId(Authentication authentication) {
        Object credentials = authentication.getCredentials();
        if (credentials instanceof Long) return (Long) credentials;
        if (credentials instanceof Integer) return ((Integer) credentials).longValue();
        return Long.parseLong(credentials.toString());
    }
}
