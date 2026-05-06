package com.infosys.neobank.repository;

import com.infosys.neobank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * AccountRepository — enforces per-user data isolation (BR-06 FR-2).
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /** Returns only accounts owned by the given userId (BR-06 FR-2) */
    List<Account> findByUserId(Long userId);

    Optional<Account> findByIdAndUserId(Long id, Long userId);

    boolean existsByAccountNumber(String accountNumber);
}
