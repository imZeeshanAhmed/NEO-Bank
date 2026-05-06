package com.infosys.neobank.dto;

import lombok.Data;

/**
 * Login request DTO (SRS §2.1.2).
 */
@Data
public class LoginRequest {
private String email;
private String password;
}