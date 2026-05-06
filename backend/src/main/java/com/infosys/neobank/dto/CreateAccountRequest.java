package com.infosys.neobank.dto;

import com.infosys.neobank.entity.Account;
import lombok.Data;

/**
 * Account creation request DTO (SRS §2.2.1).
 * userId is never accepted here — extracted from JWT SecurityContext only (BR-01 FR-2).
 */
@Data
public class CreateAccountRequest {
private Account.AccountType accountType;
}