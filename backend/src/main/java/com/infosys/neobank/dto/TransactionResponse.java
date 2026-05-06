package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction response DTO (SRS §2.2.2 — includes type, amount, description, date, balance_after).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
private Long id;
private String type;
private BigDecimal amount;
private String description;
private LocalDateTime transactionDate;
private BigDecimal balanceAfter;
private Long accountId;
}