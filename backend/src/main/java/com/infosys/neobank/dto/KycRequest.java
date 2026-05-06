package com.infosys.neobank.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KycRequest {
    private String documentType;   // AADHAAR, PAN, PASSPORT, DRIVING_LICENSE
    private String documentNumber;
    private String fullName;
}
