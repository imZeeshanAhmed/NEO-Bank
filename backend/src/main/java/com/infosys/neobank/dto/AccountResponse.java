package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account response DTO (SRS §2.2.1).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
private Long id;
private String accountNumber;
private String accountType;
private BigDecimal balance;
private Long userId;
private String ownerName;
private LocalDateTime createdAt;
}