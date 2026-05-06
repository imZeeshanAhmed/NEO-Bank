-- ============================================================
-- NeoBank Platform — DDL Script 03
-- Create transactions table (SRS Section 4.2.3)
-- Sprint 1 | Infosys PMIS | Bhubaneswar DC | Lab 4 & Lab 5
-- ============================================================

USE neobank_db;

CREATE TABLE IF NOT EXISTS transactions (
    id               BIGINT          NOT NULL AUTO_INCREMENT,
    account_id       BIGINT          NOT NULL,
    type             ENUM('DEBIT', 'CREDIT') NOT NULL,
    amount           DECIMAL(15, 2)  NOT NULL,
    description      VARCHAR(500),
    transaction_date TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    balance_after    DECIMAL(15, 2)  NOT NULL,

    CONSTRAINT pk_transactions          PRIMARY KEY (id),
    CONSTRAINT chk_amount_positive      CHECK (amount > 0),
    CONSTRAINT fk_transactions_account  FOREIGN KEY (account_id)
        REFERENCES accounts(id)
        ON DELETE RESTRICT
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- Verify
DESCRIBE transactions;

-- Final check
SHOW TABLES;
