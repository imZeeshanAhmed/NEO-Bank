package com.infosys.neobank.service;

import com.infosys.neobank.dto.KycRequest;
import com.infosys.neobank.dto.KycResponse;
import com.infosys.neobank.entity.User;
import com.infosys.neobank.exception.ResourceNotFoundException;
import com.infosys.neobank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class KycService {

    private final UserRepository userRepository;

    public KycService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public KycResponse submitKyc(Long userId, KycRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getKycStatus() == User.KycStatus.VERIFIED) {
            throw new IllegalStateException("KYC already verified");
        }

        user.setKycDocumentType(request.getDocumentType());
        user.setKycDocumentNumber(request.getDocumentNumber());
        user.setKycFullName(request.getFullName());
        user.setKycStatus(User.KycStatus.PENDING);
        user.setKycSubmittedAt(LocalDateTime.now());
        user.setKycVerifiedAt(null);

        userRepository.save(user);

        // Auto-verify for demo purposes (in production, this would be async/manual)
        return autoVerify(user);
    }

    public KycResponse getKycStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toResponse(user);
    }

    /**
     * Auto-verify KYC for demo. In production, an admin would review.
     */
    @Transactional
    public KycResponse autoVerify(User user) {
        user.setKycStatus(User.KycStatus.VERIFIED);
        user.setKycVerifiedAt(LocalDateTime.now());
        userRepository.save(user);
        return toResponse(user);
    }

    private KycResponse toResponse(User user) {
        return KycResponse.builder()
                .kycStatus(user.getKycStatus().name())
                .documentType(user.getKycDocumentType())
                .documentNumber(user.getKycDocumentNumber())
                .fullName(user.getKycFullName())
                .submittedAt(user.getKycSubmittedAt())
                .verifiedAt(user.getKycVerifiedAt())
                .build();
    }
}
