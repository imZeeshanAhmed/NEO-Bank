package com.infosys.neobank.controller;

import com.infosys.neobank.dto.*;
import com.infosys.neobank.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            Authentication authentication, @RequestBody CreateAccountRequest request) {
        Long userId = extractUserId(authentication);
        AccountResponse response = accountService.createAccount(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts(Authentication authentication) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(accountService.getMyAccounts(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long id, Authentication authentication) {
        Long userId = extractUserId(authentication);
        return ResponseEntity.ok(accountService.getAccountById(id, userId));
    }

    private Long extractUserId(Authentication authentication) {
        Object credentials = authentication.getCredentials();
        if (credentials instanceof Long) return (Long) credentials;
        if (credentials instanceof Integer) return ((Integer) credentials).longValue();
        return Long.parseLong(credentials.toString());
    }
}
