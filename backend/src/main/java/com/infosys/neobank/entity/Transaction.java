package com.infosys.neobank.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction entity — maps to the 'transactions' table (SRS Section 4.2.3).
 * Records are IMMUTABLE once written — no PUT or DELETE (BR-05 FR-2).
 * balance_after is an auditable snapshot of balance post-transaction.
 */
@Entity
@Table(name = "transactions")
@Immutable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** FK → accounts(id) ON DELETE RESTRICT */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private TransactionType type;

    /** Must be > 0 (BR-03 FR-2) */
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "description", length = 500)
    private String description;

    @CreationTimestamp
    @Column(name = "transaction_date", nullable = false, updatable = false)
    private LocalDateTime transactionDate;

    /** Immutable balance snapshot after this transaction */
    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    public enum TransactionType {
        DEBIT, CREDIT
    }
}
