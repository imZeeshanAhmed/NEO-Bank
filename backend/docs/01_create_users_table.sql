-- ============================================================
-- NeoBank Platform — DDL Script 01
-- Create users table (SRS Section 4.2.1)
-- Sprint 1 | Infosys PMIS | Bhubaneswar DC | Lab 4 & Lab 5
-- ============================================================

CREATE DATABASE IF NOT EXISTS neobank_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE neobank_db;

CREATE TABLE IF NOT EXISTS users (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255)    NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    full_name     VARCHAR(255)    NOT NULL,
    role          ENUM('ADMIN', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    is_active     BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_users       PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE      (email)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- Verify
DESCRIBE users;

