package com.infosys.neobank.repository;

import com.infosys.neobank.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * TransactionRepository — paginated history, sorted date descending (SRS §2.2.2).
 * No write-access methods exposed beyond JpaRepository.save() — immutability enforced at service layer.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Paginated transaction history for an account, sorted by transactionDate DESC (SRS §7) */
    Page<Transaction> findByAccountIdOrderByTransactionDateDesc(Long accountId, Pageable pageable);
}
