package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User profile response DTO — password hash is NEVER included (BR-06).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
private Long id;
private String fullName;
private String email;
private String role;
private Boolean isActive;
private LocalDateTime createdAt;
}