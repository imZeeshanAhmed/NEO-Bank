package com.infosys.neobank.dto;

import com.infosys.neobank.entity.Transaction;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Transaction creation request DTO (SRS §2.2.2, BR-02, BR-03 FR-2).
 */
@Data
public class CreateTransactionRequest {
private Transaction.TransactionType type;

    /**
     * BR-03 FR-2: amount must be strictly > 0.
     */
private BigDecimal amount;
private String description;
}