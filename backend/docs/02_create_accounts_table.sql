-- ============================================================
-- NeoBank Platform — DDL Script 02
-- Create accounts table (SRS Section 4.2.2)
-- Sprint 1 | Infosys PMIS | Bhubaneswar DC | Lab 4 & Lab 5
-- ============================================================

USE neobank_db;

CREATE TABLE IF NOT EXISTS accounts (
    id             BIGINT          NOT NULL AUTO_INCREMENT,
    user_id        BIGINT          NOT NULL,
    account_number VARCHAR(20)     NOT NULL,
    balance        DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    account_type   ENUM('SAVINGS', 'CURRENT') NOT NULL,
    created_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_accounts             PRIMARY KEY (id),
    CONSTRAINT uq_accounts_number      UNIQUE      (account_number),
    CONSTRAINT fk_accounts_user        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- Verify
DESCRIBE accounts;
