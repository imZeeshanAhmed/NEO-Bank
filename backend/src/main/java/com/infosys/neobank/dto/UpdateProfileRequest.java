package com.infosys.neobank.dto;

import lombok.Data;

/**
 * Profile update request DTO (SRS §2.1.4 — PUT /api/users/me).
 */
@Data
public class UpdateProfileRequest {
private String fullName;
}