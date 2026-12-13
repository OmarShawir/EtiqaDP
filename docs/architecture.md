# EtiqaDP — Structure and Architecture

SCSE 3203 Special Topics | Semester 1 2026/2027 | Group 6

---

## 1. Architectural style

A **layered monolith** built with **Spring MVC** (Spring Boot) and **server-side rendered Thymeleaf views**. One deployable application, one MySQL database, eight feature modules organised as packages.

```mermaid
flowchart TD
    B[Browser] --> F[Spring Security filter chain<br/>session, CSRF, role rules]
    F --> C[Controllers<br/>request handling, form binding, view selection]
    C --> S[Services<br/>business rules, transactions, ownership checks]
    S --> R[Repositories<br/>Spring Data JPA]
    R --> D[(MySQL: etiqadp)]
    C --> V[Thymeleaf templates<br/>shared layout and fragments]
```

| Layer | Responsibility | Must not |
|---|---|---|
| Security filter | Authentication, CSRF, role-based URL rules | Contain business logic |
| Controller | Bind forms, call one service, add model data, return a view or redirect | Contain business rules or database code |
| Service | Business rules, validation logic, `@Transactional` boundaries, ownership checks | Know about HTML or HTTP |
| Repository | Queries and persistence | Contain business rules |
| Model | JPA entities, enums | Contain view logic |
| DTO / Form | Request and display objects with Bean Validation | Be the JPA entity |

Technology: Spring Boot (Spring Framework 7 line, as generated for this project), Java 17 target, Spring MVC, Thymeleaf, Spring Data JPA (Hibernate), Spring Security, MySQL 8, Bootstrap 5, Maven. Confirm any API that differs in this version before relying on older tutorials.

---

## 2. Project structure

```
EtiqaDP/
├── README.md
├── CONTRIBUTING.md
├── pom.xml
├── .github/                       CI workflow, PR template, CODEOWNERS
├── scripts/github-setup.sh        one-time GitHub setup (labels, branch protection, issues)
├── docs/
│   ├── requirements.md
│   ├── pages.md
│   ├── architecture.md
│   ├── DESIGN.md
│   ├── decisions.md
│   └── demo-script.md
└── src/
    ├── main/
    │   ├── java/com/etiqa/dp/
    │   │   ├── DpApplication.java
    │   │   ├── common/
    │   │   │   ├── config/        SecurityConfig, DataSeeder, GlobalModelAdvice (navbar data)
    │   │   │   ├── exception/     BusinessRuleException, NotFoundException, InsufficientFundsException,
    │   │   │   │                  DuplicateTransactionException, GlobalExceptionHandler
    │   │   │   └── security/      AppUserDetails, CurrentUser helper, CustomUserDetailsService
    │   │   ├── web/               AuthController (PG-01..03), HomeController (PG-04..07, styleguide)
    │   │   ├── user/              M1   controller/ service/ repository/ model/ dto/
    │   │   ├── audit/             M1   AuditService, AuditLog (shared)
    │   │   ├── catalog/           M2   Product, Policy, PolicyHistory
    │   │   ├── payout/            M3   Payout
    │   │   ├── approval/          M4   approval and reconciliation
    │   │   ├── wallet/            M5   WalletService, WalletAccount, WalletTransaction
    │   │   ├── withdrawal/        M6   BankAccount, WithdrawalRequest, MockBankService
    │   │   ├── reinvest/          M7   Reinvestment
    │   │   ├── donation/          M8   DonationCause, Donation
    │   │   └── notification/      M8   NotificationService, Notification (shared)
    │   └── resources/
    │       ├── templates/
    │       │   ├── layout/        base layout (Team Leader)
    │       │   ├── fragments/     navbar, flash, pagination, badge, money, field, empty, confirm, timeline
    │       │   ├── auth/          landing, login, register
    │       │   ├── home/          customer, officer, admin (placeholders until owners replace them)
    │       │   ├── error/         403, 404, 500
    │       │   ├── dev/           styleguide
    │       │   ├── user/  catalog/  payout/  approval/
    │       │   └── wallet/  withdrawal/  reinvest/  donation/  notification/
    │       ├── static/            css/, js/, img/
    │       └── application.properties
    └── test/
        ├── java/com/etiqa/dp/     unit and integration tests, mirrored by module
        └── resources/             application-test.properties (H2 in memory)
```

Rules:
- **Templates are grouped by module** so ownership is clear (each member owns their folders). **URLs are grouped by role** so security rules are simple.
- A module may have several controllers, for example `CustomerPayoutController` and `OfficerPayoutController`.
- A module may call another module's **service interface**, never its repository or entities directly where avoidable (see section 5).

---

## 3. Module dependencies

```mermaid
flowchart LR
    M4[M4 Approval] --> W[M5 WalletService]
    M6[M6 Withdrawal] --> W
    M7[M7 Reinvest] --> W
    M8[M8 Donation] --> W
    M4 --> M3[M3 Payout]
    M3 --> M2[M2 Catalog]
    M7 --> M2
    M1[M1 User] --> W
    M3 --> N[NotificationService]
    M4 --> N
    M6 --> N
    M7 --> N
    M3 --> A[AuditService]
    M4 --> A
    M1 --> A
```

**Shared services (agree their interfaces first):**

| Service | Owner | Used by |
|---|---|---|
| `WalletService` | Najmeldeen (M5) | M1 (create wallet), M4, M6, M7, M8 |
| `NotificationService` | Hosam (M8) | M3, M4, M6, M7 |
| `AuditService` | Omar (M1) | M1, M3, M4, M6 |
| `CurrentUser` helper | Omar (M1) | All controllers and services |

`WalletService` contract:

```java
public interface WalletService {
    WalletAccount createWallet(Long customerId);                         // balance 0.00, ACTIVE; called by registration
    WalletTransaction credit(Long customerId, BigDecimal amount, TransactionType type,
                             String reference, String description);
    WalletTransaction debit(Long customerId, BigDecimal amount, TransactionType type,
                            String reference, String description);   // throws InsufficientFundsException
    WalletTransaction refund(Long customerId, BigDecimal amount, String originalReference,
                             String refundReference, String description);
    BigDecimal getBalance(Long customerId);
}
```

Reference convention: `PAYOUT-{id}`, `WDR-{id}`, `WDR-{id}-REFUND`, `RNW-{id}`, `DON-{id}`.
A repeated reference throws `DuplicateTransactionException`; the caller treats it as "already done".

`NotificationService` and `AuditService` contracts:

```java
void notify(Long userId, NotificationType type, String title, String message, String linkUrl);
void log(Long actorId, String action, String entityType, Long entityId, String details);
```

---

## 4. Security architecture

- **Authentication:** Spring Security form login, `BCryptPasswordEncoder`, session-based, CSRF enabled. `CustomUserDetailsService` loads users from the `User` table; deactivated users are rejected.
- **Authorization layer 1 (URL):**

| Pattern | Rule |
|---|---|
| `/`, `/login`, `/register`, `/css/**`, `/js/**`, `/img/**`, `/error/**` | public |
| `/styleguide` | public, **development only**: remove from the public list before the Phase 2 demo |
| `/customer/**` | role CUSTOMER |
| `/officer/**` | role OFFICER (selected read-only pages also ADMIN) |
| `/admin/**` | role ADMIN |
| `/profile/**`, `/notifications` | any authenticated user |

- **Authorization layer 2 (ownership):** every service method that reads or changes a customer record takes the current user and checks that the record belongs to them. A record that belongs to someone else is treated as missing (`NotFoundException` → 404 page), so the app never reveals that it exists. This is what stops ID tampering in URLs. 403 is only for a page the role may not open (layer 1) and for rule-based refusals such as self-approval.
- **Role assignment:** only `UserService.changeRole` (Admin only). The registration form never accepts a role.
- **Deactivated accounts:** blocked at login (`isEnabled() = false`). A session that is already open is not re-checked by Spring on each request, so when M1 adds deactivation it must also expire that user's sessions (`SessionRegistry.getAllSessions(...).forEach(SessionInformation::expireNow)`).
- **Errors:** `GlobalExceptionHandler` (`@ControllerAdvice`) maps exceptions to friendly pages and flash messages; no stack traces in the browser.

---

## 5. Transaction and consistency design

This is the most important technical area and is tested explicitly.

**Boundaries.** Each use case is one `@Transactional` service method. `WalletService` methods use the default propagation, so they **join** the caller's transaction.

| Use case | Single transaction contains |
|---|---|
| Approve payout | check not creator, check status PENDING_REVIEW, set APPROVED, `walletService.credit`, audit log, notification |
| Accept withdrawal | validate, `walletService.debit`, create withdrawal PENDING with bank snapshot |
| Fail withdrawal | set FAILED, `walletService.refund` once |
| Confirm reinvestment | recheck, `walletService.debit`, create or update policy, set COMPLETED |
| Donate | validate cause, `walletService.debit`, create donation |

If any step throws, everything rolls back, so a payout stays pending and no balance changes.

**Preventing overspending (concurrency).** `WalletService` loads the wallet row with a pessimistic write lock (`@Lock(PESSIMISTIC_WRITE)` on the repository query). Concurrent debits for the same wallet run one after another, so the balance check is always against the latest value.

**Preventing duplicates.**
- Unique constraint on `WalletTransaction.reference`.
- `@Version` on `Payout` (optimistic locking) plus a status check, so two simultaneous approvals produce one credit.
- Withdrawal refund is guarded by the unique refund reference `WDR-{id}-REFUND`.

**Balance integrity.** `WalletTransaction` stores `balanceAfter`. The wallet balance is updated in the same transaction as the transaction row, so balance always equals the sum of postings. Reconciliation can verify it.

### Approval sequence

```mermaid
sequenceDiagram
    actor O2 as Officer 2
    participant C as ApprovalController
    participant S as ApprovalService
    participant W as WalletService
    participant DB as MySQL
    O2->>C: POST approve payout 12
    C->>S: approve(12, officer2)
    S->>DB: load payout 12 (version)
    S->>S: creator != officer2 and status = PENDING_REVIEW
    S->>W: credit(customer, 200.00, PAYOUT-12)
    W->>DB: lock wallet row, insert transaction, update balance
    S->>DB: set APPROVED, decision data, audit log
    S-->>C: success (commit)
    C-->>O2: redirect with success message
```

---

## 6. Data model

```mermaid
erDiagram
    USER ||--o| WALLET_ACCOUNT : owns
    USER ||--o{ POLICY : holds
    PRODUCT ||--o{ POLICY : defines
    USER ||--o{ PAYOUT : receives
    POLICY ||--o{ PAYOUT : linked_to
    WALLET_ACCOUNT ||--o{ WALLET_TRANSACTION : records
    PAYOUT ||--o| RECONCILIATION_RECORD : checked_by
    WALLET_TRANSACTION ||--o| RECONCILIATION_RECORD : matched_with
    USER ||--o{ BANK_ACCOUNT : saves
    BANK_ACCOUNT ||--o{ WITHDRAWAL_REQUEST : used_by
    USER ||--o{ REINVESTMENT : requests
    PRODUCT ||--o{ REINVESTMENT : bought_in
    DONATION_CAUSE ||--o{ DONATION : receives
    USER ||--o{ DONATION : makes
    USER ||--o{ NOTIFICATION : gets
    USER ||--o{ AUDIT_LOG : performs
```

### Entities

| Entity | Key fields | Module |
|---|---|---|
| `User` | id, name, email (unique), phone, passwordHash, role, active, createdAt | M1 |
| `AuditLog` | id, actorId, action, entityType, entityId, details, createdAt | M1 |
| `Product` | id, name, type (INSURANCE / TAKAFUL), description, premium, active | M2 |
| `Policy` | id, customer, product, status, startDate, renewalDate, premium | M2 |
| `PolicyHistory` | id, policy, event (PURCHASED / RENEWED), amount, eventDate, reference | M2 |
| `Payout` | id, customer, policy, type, amount, status, remarks, createdBy, submittedAt, decidedBy, decidedAt, decisionReason, version | M3, M4 |
| `ReconciliationRecord` | id, payout, walletTransaction, status, note, checkedBy, checkedAt | M4 |
| `WalletAccount` | id, customer (unique), balance, status | M5 |
| `WalletTransaction` | id, wallet, direction, type, amount, balanceAfter, reference (unique), description, createdAt | M5 |
| `BankAccount` | id, customer, bankName, holderName, accountNumber, active | M6 |
| `WithdrawalRequest` | id, customer, bankAccount, bankSnapshot (name, holder, number), amount, status, requestedAt, completedAt | M6 |
| `Reinvestment` | id, customer, policy (nullable), product, amount, status, createdAt, confirmedAt | M7 |
| `DonationCause` | id, name, description, active | M8 |
| `Donation` | id, customer, cause, amount, reference, createdAt | M8 |
| `Notification` | id, user, type, title, message, linkUrl, read, createdAt | M8 |

### Enums

| Enum | Values |
|---|---|
| `Role` | CUSTOMER, OFFICER, ADMIN |
| `PayoutType` | CLAIM, SURRENDER, SURPLUS_SHARING, CASHBACK |
| `PayoutStatus` | DRAFT, PENDING_REVIEW, APPROVED, REJECTED, CANCELLED |
| `WalletStatus` | ACTIVE, SUSPENDED |
| `Direction` | CREDIT, DEBIT |
| `TransactionType` | PAYOUT_CREDIT, WITHDRAWAL_DEBIT, WITHDRAWAL_REFUND, REINVESTMENT_DEBIT, DONATION_DEBIT, OPENING_BALANCE (seed data only) |
| `WithdrawalStatus` | PENDING, PROCESSING, COMPLETED, FAILED |
| `ReinvestmentStatus` | PENDING, COMPLETED, CANCELLED |
| `ReconciliationStatus` | MATCHED, MISSING_CREDIT, AMOUNT_MISMATCH, RESOLVED |
| `NotificationType` | PAYOUT_CREDITED, PAYOUT_REJECTED, WITHDRAWAL_COMPLETED, WITHDRAWAL_FAILED, REINVESTMENT_COMPLETED, DONATION_MADE, WALLET_STATUS_CHANGED, RENEWAL_REMINDER |
| `PolicyStatus` | ACTIVE, EXPIRED (the "Due soon" badge is computed from the renewal date, not stored) |

Conventions: tables in `snake_case`; enums stored as text with `@Enumerated(EnumType.STRING)` **and** `@JdbcTypeCode(SqlTypes.VARCHAR)` (without it Hibernate creates a MySQL `ENUM` column, and adding a value later breaks every existing database); money `DECIMAL(15,2)` mapped to `BigDecimal`; every entity has `createdAt`; time zone Asia/Kuala_Lumpur; foreign keys enforced; no physical deletes for financial or history data.

---

## 7. View architecture

- **Server-side rendering with Thymeleaf fragments.** One `layout/base.html` fragment receives page title and content; pages insert their content with `th:replace`. No extra layout dialect dependency.
- **Bootstrap 5** for layout and components, plus one shared stylesheet with the Etiqa palette (Etiqa yellow and black; see DESIGN.md).
- **Post/Redirect/Get** after every form submit, with flash attributes for messages.
- **Forms** bind to form objects (DTOs) with Bean Validation annotations; errors are shown per field.
- **Navbar** is a fragment that renders menus by role using Spring Security's Thymeleaf integration.
- **Little JavaScript:** only for small helpers (policy dropdown loading by customer, confirm modal). Business rules are never only in JavaScript.

---

## 8. Mock bank and background processing

`MockBankService` (M6) simulates the bank.

- A scheduled task moves `PENDING` requests to `PROCESSING`, then to `COMPLETED` or `FAILED` after a short delay.
- **Demo failure rule (proposed):** an account number ending in `0000` always fails; all others succeed.
- The admin **mock-bank console** (PG-67) can advance a request immediately or force a failure, so the demo is reliable.
- Failure calls `WalletService.refund` once.

---

## 9. Configuration and seed data

- `application.properties`: datasource (`etiqadp`, development user, `createDatabaseIfNotExist`), JPA `ddl-auto=update` (development), `open-in-view=false`, `thymeleaf.cache=false`, time zone.
- Real secrets are never committed. Local development credentials are documented in the README.
- `DataSeeder` (runs only when the database is empty) creates:
  - 2 officers, 1 admin, 3 customers with wallets
  - 4–5 products, 1–2 policies per customer
  - 2 donation causes
- Seed user emails use the `@etiqadp.test` domain. Their development passwords are defined in the seeder only.

---

## 10. Testing strategy

| Level | Scope | Owner |
|---|---|---|
| Service unit tests | Wallet rules, approval rules, validation | Each module owner |
| Integration tests | Approval + credit atomicity, withdrawal refund once, concurrent debits | Najmeldeen and Omer |
| Security tests | Role access, ownership (customer A cannot open customer B's record) | Omar |
| Manual demo checklist | Scenarios A1–A14 in requirements.md | All, before each demo |

Mandatory shared tests: duplicate approval, self-approval, overspending (including concurrent), failed withdrawal refund once, access to another customer's record.

---

## 11. Build order

1. **Foundation (Team Leader):** security config, `User`/`Role`, base layout, error handling, seed data skeleton.
2. **Contracts:** `WalletService`, `NotificationService` and `AuditService` interfaces with simple implementations.
3. **Pages (Phase 1):** each owner builds their pages in `templates/<module>/` against the shared layout, with sample data.
4. **Logic (Phase 2):** wallet and approval first (the critical path), then withdrawal, reinvestment, donation, notifications, reports.
5. **Integration and tests:** run scenarios A1–A14 together.

---

## 12. Decisions to confirm with the team

Status and defaults: see [`decisions.md`](decisions.md).

| # | Decision | Proposal |
|---|---|---|
| 1 | Mock bank failure rule | Account number ending `0000` fails, plus admin console |
| 2 | Withdrawal limits | Minimum RM1, maximum equal to balance |
| 3 | Officer notifications | Creator officer is notified when their payout is approved or rejected |
| 4 | Statement export | Print view in Phase 2, CSV only if time allows |
| 5 | Registration fields | Name, email, phone, password |
| 6 | Customer ID for officers | Select customer from a searchable list on the payout form |
| 7 | Renewal reminder window | 30 days before the renewal date |
