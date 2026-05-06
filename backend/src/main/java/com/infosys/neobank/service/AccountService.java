package com.infosys.neobank.service;

import com.infosys.neobank.dto.AccountResponse;
import com.infosys.neobank.dto.CreateAccountRequest;
import com.infosys.neobank.entity.Account;
import com.infosys.neobank.entity.User;
import com.infosys.neobank.exception.AccessDeniedException;
import com.infosys.neobank.exception.ResourceNotFoundException;
import com.infosys.neobank.repository.AccountRepository;
import com.infosys.neobank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * AccountService — account creation, listing, ownership enforcement (SRS §2.2.1, §6.5).
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository    = userRepository;
    }

    // ------------------------------------------------------------------ //
    //  Create Account (SRS §2.2.1)
    // ------------------------------------------------------------------ //

    /**
     * BR-01 FR-2: userId ALWAYS from SecurityContext, never from request body.
     * Auto-generates unique account number (UUID-based, §6.5).
     */
    @Transactional
    public AccountResponse createAccount(Long authenticatedUserId, CreateAccountRequest request) {
        User owner = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + authenticatedUserId));

        // KYC enforcement: user must be verified before opening an account
        if (owner.getKycStatus() != User.KycStatus.VERIFIED) {
            throw new IllegalStateException("KYC verification required before opening an account. Current status: " + owner.getKycStatus());
        }

        Account account = Account.builder()
                .user(owner)
                .accountNumber(generateAccountNumber())
                .accountType(request.getAccountType())
                .balance(BigDecimal.ZERO)
                .build();

        Account saved = accountRepository.save(account);
        return toAccountResponse(saved);
    }

    // ------------------------------------------------------------------ //
    //  List Accounts (BR-06 FR-2)
    // ------------------------------------------------------------------ //

    /** Returns ONLY accounts owned by the authenticated user */
    public List<AccountResponse> getMyAccounts(Long authenticatedUserId) {
        return accountRepository.findByUserId(authenticatedUserId)
                .stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ //
    //  Get Single Account (BR-04, BR-06 FR-2)
    // ------------------------------------------------------------------ //

    /**
     * BR-04: 404 if account does not exist.
     * BR-06: 403 if authenticated user does not own the account.
     */
    public AccountResponse getAccountById(Long accountId, Long authenticatedUserId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with id: " + accountId));

        if (!account.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException(
                    "You do not have access to account: " + accountId);
        }

        return toAccountResponse(account);
    }

    // ------------------------------------------------------------------ //
    //  Internal — used by TransactionService
    // ------------------------------------------------------------------ //

    public Account getAccountEntityById(Long accountId, Long authenticatedUserId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with id: " + accountId));

        if (!account.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException(
                    "You do not have access to account: " + accountId);
        }
        return account;
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    /**
     * Generates unique account number: "NB" + 12 numeric chars from UUID (§6.5).
     */
    private String generateAccountNumber() {
        String base;
        do {
            base = "NB" + UUID.randomUUID().toString().replaceAll("[^0-9]", "")
                               .substring(0, 12);
        } while (accountRepository.existsByAccountNumber(base));
        return base;
    }

    public AccountResponse toAccountResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType().name())
                .balance(account.getBalance())
                .userId(account.getUser().getId())
                .ownerName(account.getUser().getFullName())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
