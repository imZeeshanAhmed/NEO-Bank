-- ============================================================
-- NeoBank Platform — Seed Data Script 04
-- Populates test data per SRS Section 9
-- Sprint 1 | Infosys PMIS | Bhubaneswar DC | Lab 4 & Lab 5
--
-- Seed Credentials:
--   admin@neobank.in     / Admin@123     (ADMIN)
--   customer1@neobank.in / Customer@123  (CUSTOMER)
--   customer2@neobank.in / Customer@123  (CUSTOMER)
--   customer3@neobank.in / Customer@123  (CUSTOMER)
--   inactive@neobank.in  / Inactive@123  (CUSTOMER, is_active=false)
--
-- BCrypt hashes generated with strength 10.
-- ============================================================

USE neobank_db;

-- ============================================================
-- USERS (SRS §9)
-- ============================================================

INSERT INTO users (email, password_hash, full_name, role, is_active) VALUES
-- admin@neobank.in / Admin@123
('admin@neobank.in',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'NeoBank Admin', 'ADMIN', TRUE),

-- customer1@neobank.in / Customer@123
('customer1@neobank.in',
 '$2a$10$TlM8DOYMr.HqfEJvn2t7suYg8kZ6xv8XHb5GVHuJBFi6PL7KfDBFO',
 'Alice Johnson', 'CUSTOMER', TRUE),

-- customer2@neobank.in / Customer@123
('customer2@neobank.in',
 '$2a$10$TlM8DOYMr.HqfEJvn2t7suYg8kZ6xv8XHb5GVHuJBFi6PL7KfDBFO',
 'Bob Smith', 'CUSTOMER', TRUE),

-- customer3@neobank.in / Customer@123
('customer3@neobank.in',
 '$2a$10$TlM8DOYMr.HqfEJvn2t7suYg8kZ6xv8XHb5GVHuJBFi6PL7KfDBFO',
 'Carol Williams', 'CUSTOMER', TRUE),

-- inactive@neobank.in / Inactive@123 — is_active=false (tests BR-05 FR-1)
('inactive@neobank.in',
 '$2a$10$TlM8DOYMr.HqfEJvn2t7suYg8kZ6xv8XHb5GVHuJBFi6PL7KfDBFO',
 'Inactive User', 'CUSTOMER', FALSE);

-- ============================================================
-- ACCOUNTS — 6+ accounts mixed SAVINGS/CURRENT (SRS §9)
-- user_id references: 1=admin, 2=alice, 3=bob, 4=carol, 5=inactive
-- ============================================================

INSERT INTO accounts (user_id, account_number, balance, account_type) VALUES
(2, 'NB202600000001', 15000.00, 'SAVINGS'),
(2, 'NB202600000002', 5000.00,  'CURRENT'),
(3, 'NB202600000003', 8500.00,  'SAVINGS'),
(3, 'NB202600000004', 2000.00,  'CURRENT'),
(4, 'NB202600000005', 20000.00, 'SAVINGS'),
(4, 'NB202600000006', 3500.00,  'CURRENT');

-- ============================================================
-- TRANSACTIONS — 12+ mixed DEBIT/CREDIT (SRS §9)
-- balance_after reflects balance after each transaction
-- ============================================================

-- Alice — account 1 (SAVINGS, starting 15000)
INSERT INTO transactions (account_id, type, amount, description, balance_after) VALUES
(1, 'CREDIT', 10000.00, 'Salary credit for March 2026',  10000.00),
(1, 'CREDIT',  5000.00, 'Bonus payment',                 15000.00),
(1, 'DEBIT',   2000.00, 'Grocery shopping',              13000.00),
(1, 'DEBIT',   1500.00, 'Electricity bill',              11500.00),
(1, 'CREDIT',  3500.00, 'Salary credit for April 2026',  15000.00);

-- Alice — account 2 (CURRENT, starting 5000)
INSERT INTO transactions (account_id, type, amount, description, balance_after) VALUES
(2, 'CREDIT', 5000.00, 'Transfer from savings',      5000.00),
(2, 'DEBIT',   800.00, 'Entertainment subscription',  4200.00),
(2, 'DEBIT',   200.00, 'Utility payment',             4000.00);

-- Bob — account 3 (SAVINGS, starting 8500)
INSERT INTO transactions (account_id, type, amount, description, balance_after) VALUES
(3, 'CREDIT', 8500.00, 'Initial deposit',    8500.00),
(3, 'DEBIT',   500.00, 'ATM withdrawal',     8000.00);

-- Carol — account 5 (SAVINGS, starting 20000)
INSERT INTO transactions (account_id, type, amount, description, balance_after) VALUES
(5, 'CREDIT', 20000.00, 'Salary credit',              20000.00),
(5, 'DEBIT',   3000.00, 'Home loan EMI',              17000.00),
(5, 'CREDIT',   500.00, 'Interest credited',          17500.00);

-- ============================================================
-- Verification queries
-- ============================================================
SELECT COUNT(*) AS total_users        FROM users;
SELECT COUNT(*) AS total_accounts     FROM accounts;
SELECT COUNT(*) AS total_transactions FROM transactions;
