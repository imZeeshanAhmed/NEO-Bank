package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * JWT login response DTO (SRS §2.1.2 — BR-04: token carries userId, email, role, expiry).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
private String token;
@Builder.Default
    private String tokenType = "Bearer";
private Long userId;
private String email;
private String role;
private Long expiresIn;
}