package com.infosys.neobank.controller;

import com.infosys.neobank.dto.*;
import com.infosys.neobank.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts/{accountId}/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @PathVariable Long accountId,
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long userId = extractUserId(authentication);
        Page<TransactionResponse> result = transactionService.getTransactions(accountId, userId, page, size);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(
            @PathVariable Long accountId,
            Authentication authentication, @RequestBody CreateTransactionRequest request) {
        Long userId = extractUserId(authentication);
        TransactionResponse response = transactionService.createTransaction(accountId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private Long extractUserId(Authentication authentication) {
        Object credentials = authentication.getCredentials();
        if (credentials instanceof Long) return (Long) credentials;
        if (credentials instanceof Integer) return ((Integer) credentials).longValue();
        return Long.parseLong(credentials.toString());
    }
}
