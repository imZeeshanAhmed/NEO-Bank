# NeoBank Backend — Sprint 1

## Technology Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2.4 · Java 17 |
| Security | Spring Security · JWT (JJWT 0.12.5) · BCrypt |
| ORM | Spring Data JPA · Hibernate · MySQL 8.0+ |
| Build | Maven |
| API Docs | Swagger / OpenAPI (`springdoc-openapi 2.4.0`) |

---

## Project Structure

```
backend/
├── pom.xml
├── docs/
│   ├── 01_create_users_table.sql
│   ├── 02_create_accounts_table.sql
│   ├── 03_create_transactions_table.sql
│   └── 04_seed_data.sql
└── src/
    ├── main/
    │   ├── java/com/infosys/neobank/
    │   │   ├── NeoBankApplication.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── UserController.java
    │   │   │   ├── AccountController.java
    │   │   │   └── TransactionController.java
    │   │   ├── service/
    │   │   │   ├── AuthService.java
    │   │   │   ├── UserService.java
    │   │   │   ├── AccountService.java
    │   │   │   └── TransactionService.java
    │   │   ├── entity/
    │   │   │   ├── User.java
    │   │   │   ├── Account.java
    │   │   │   └── Transaction.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── AccountRepository.java
    │   │   │   └── TransactionRepository.java
    │   │   ├── dto/
    │   │   │   ├── RegisterRequest.java
    │   │   │   ├── LoginRequest.java
    │   │   │   ├── AuthResponse.java
    │   │   │   ├── UserResponse.java
    │   │   │   ├── UpdateProfileRequest.java
    │   │   │   ├── CreateAccountRequest.java
    │   │   │   ├── AccountResponse.java
    │   │   │   ├── CreateTransactionRequest.java
    │   │   │   ├── TransactionResponse.java
    │   │   │   └── ApiErrorResponse.java
    │   │   ├── security/
    │   │   │   ├── JwtUtil.java
    │   │   │   ├── JwtAuthFilter.java
    │   │   │   ├── UserDetailsServiceImpl.java
    │   │   │   └── SecurityConfig.java
    │   │   └── exception/
    │   │       ├── EmailAlreadyExistsException.java
    │   │       ├── ResourceNotFoundException.java
    │   │       ├── AccessDeniedException.java
    │   │       ├── InsufficientFundsException.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/infosys/neobank/
            ├── JwtUtilTest.java
            └── AuthControllerIntegrationTest.java
```

---

## Prerequisites

- **Java 17+** — `java -version`
- **Maven 3.8+** — `mvn -version`
- **MySQL 8.0+** — running on `localhost:3306`

---

## Database Setup (SRS §5.2)

### Step 1 — Create DB & User

```sql
CREATE DATABASE neobank_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'neobank_user'@'localhost' IDENTIFIED BY 'NeoBank@2026';
GRANT ALL PRIVILEGES ON neobank_db.* TO 'neobank_user'@'localhost';
FLUSH PRIVILEGES;
```

### Step 2 — Run DDL Scripts (in order)

```bash
mysql -u neobank_user -p neobank_db < docs/01_create_users_table.sql
mysql -u neobank_user -p neobank_db < docs/02_create_accounts_table.sql
mysql -u neobank_user -p neobank_db < docs/03_create_transactions_table.sql
```

### Step 3 — Seed Test Data

```bash
mysql -u neobank_user -p neobank_db < docs/04_seed_data.sql
```

---

## Running the Application

```bash
cd backend
mvn spring-boot:run
```

Server starts at **http://localhost:8080**

---

## API Documentation

Swagger UI: **http://localhost:8080/swagger-ui.html**  
OpenAPI JSON: **http://localhost:8080/v3/api-docs**

---

## API Reference

### FR-1 — Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Open | Register new user (201 / 409 / 400) |
| POST | `/api/auth/login` | Open | Login, get JWT (200 / 401 / 403) |
| GET | `/api/users/me` | JWT | Get own profile |
| PUT | `/api/users/me` | JWT | Update own profile |
| GET | `/api/admin/users` | ADMIN | List all users |

### FR-2 — Banking

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/accounts` | JWT | Create account (201) |
| GET | `/api/accounts` | JWT | List own accounts |
| GET | `/api/accounts/{id}` | JWT | Get account (403/404) |
| GET | `/api/accounts/{id}/transactions` | JWT | Paginated history |
| POST | `/api/accounts/{id}/transactions` | JWT | Debit/Credit (422 overdraft) |

---

## Test Credentials (Seed Data)

| Email | Password | Role | Active |
|---|---|---|---|
| `admin@neobank.in` | `Admin@123` | ADMIN | ✅ |
| `customer1@neobank.in` | `Customer@123` | CUSTOMER | ✅ |
| `customer2@neobank.in` | `Customer@123` | CUSTOMER | ✅ |
| `customer3@neobank.in` | `Customer@123` | CUSTOMER | ✅ |
| `inactive@neobank.in` | `Inactive@123` | CUSTOMER | ❌ (tests BR-05) |

---

## Running Tests

```bash
mvn test
```

---

## Business Rules Implemented

| Rule | Description | HTTP |
|---|---|---|
| BR-01 FR-1 | Duplicate email rejected | 409 |
| BR-02 FR-1 | Weak password rejected | 400 |
| BR-03 FR-1 | Missing/invalid JWT | 401 |
| BR-04 FR-1 | JWT carries userId, email, role, expiry (24h) | — |
| BR-05 FR-1 | Inactive user login blocked | 403 |
| BR-06 FR-1 | BCrypt hashing — plain-text never stored | — |
| BR-01 FR-2 | Account ownership from JWT only | — |
| BR-02 FR-2 | Debit > balance rejected before DB write | 422 |
| BR-03 FR-2 | Amount ≤ 0 rejected | 400 |
| BR-04 FR-2 | Invalid/missing account ID | 404/403 |
| BR-05 FR-2 | Transactions immutable — no PUT/DELETE | — |
| BR-06 FR-2 | Account listing scoped to authenticated user | — |
