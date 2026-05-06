package com.infosys.neobank.service;

import com.infosys.neobank.dto.CreateTransactionRequest;
import com.infosys.neobank.dto.TransactionResponse;
import com.infosys.neobank.entity.Account;
import com.infosys.neobank.entity.Transaction;
import com.infosys.neobank.exception.InsufficientFundsException;
import com.infosys.neobank.repository.AccountRepository;
import com.infosys.neobank.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * TransactionService — transaction engine with overdraft prevention (SRS §2.2.2, §2.2.3, §6.6).
 *
 * BR-02 FR-2: debit > balance → HTTP 422 BEFORE any DB write.
 * BR-03 FR-2: amount ≤ 0 → HTTP 400 (enforced at DTO level via @DecimalMin).
 * BR-05 FR-2: records are immutable — no update or delete.
 * @Transactional ensures atomic balance update + record insert.
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    public TransactionService(TransactionRepository transactionRepository,
                               AccountRepository accountRepository,
                               AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository     = accountRepository;
        this.accountService        = accountService;
    }

    // ------------------------------------------------------------------ //
    //  Create Transaction (SRS §2.2.2, §6.6)
    // ------------------------------------------------------------------ //

    /**
     * Steps (SRS §6.6):
     * 1. Validate ownership (403 / 404).
     * 2. Validate amount > 0 (enforced at DTO — 400).
     * 3. Overdraft check for DEBIT (422 before any DB write — BR-02 FR-2).
     * 4. @Transactional: update balance + insert immutable transaction record.
     * 5. Store balance_after as audit snapshot.
     */
    @Transactional
    public TransactionResponse createTransaction(Long accountId,
                                                  Long authenticatedUserId,
                                                  CreateTransactionRequest request) {
        // Step 1: ownership check (403 / 404)
        Account account = accountService.getAccountEntityById(accountId, authenticatedUserId);

        BigDecimal amount = request.getAmount();
        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance;

        if (request.getType() == Transaction.TransactionType.DEBIT) {
            // Step 3: BR-02 FR-2 — overdraft prevention
            if (amount.compareTo(currentBalance) > 0) {
                throw new InsufficientFundsException(
                        String.format("Insufficient funds. Available balance: %.2f, Requested: %.2f",
                                currentBalance, amount));
            }
            newBalance = currentBalance.subtract(amount);
        } else {
            newBalance = currentBalance.add(amount);
        }

        // Step 4: atomic balance update
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Step 5: immutable transaction record with balance_after snapshot
        Transaction transaction = Transaction.builder()
                .account(account)
                .type(request.getType())
                .amount(amount)
                .description(request.getDescription())
                .balanceAfter(newBalance)
                .build();

        Transaction saved = transactionRepository.save(transaction);
        return toTransactionResponse(saved);
    }

    // ------------------------------------------------------------------ //
    //  Get Paginated History (SRS §2.2.2, §6.6)
    // ------------------------------------------------------------------ //

    /**
     * Ownership validated → paginated history, sorted date descending.
     */
    public Page<TransactionResponse> getTransactions(Long accountId,
                                                      Long authenticatedUserId,
                                                      int page,
                                                      int size) {
        // Ownership check (403 / 404)
        accountService.getAccountEntityById(accountId, authenticatedUserId);

        Pageable pageable = PageRequest.of(page, size);
        return transactionRepository
                .findByAccountIdOrderByTransactionDateDesc(accountId, pageable)
                .map(this::toTransactionResponse);
    }

    // ------------------------------------------------------------------ //
    //  Mapper
    // ------------------------------------------------------------------ //

    private TransactionResponse toTransactionResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .type(t.getType().name())
                .amount(t.getAmount())
                .description(t.getDescription())
                .transactionDate(t.getTransactionDate())
                .balanceAfter(t.getBalanceAfter())
                .accountId(t.getAccount().getId())
                .build();
    }
}
