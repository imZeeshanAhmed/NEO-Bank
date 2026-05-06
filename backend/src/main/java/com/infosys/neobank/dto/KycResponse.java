package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KycResponse {
    private String kycStatus;
    private String documentType;
    private String documentNumber;
    private String fullName;
    private LocalDateTime submittedAt;
    private LocalDateTime verifiedAt;
}
