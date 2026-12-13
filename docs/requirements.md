# EtiqaDP — Requirements Specification

SCSE 3203 Special Topics | Semester 1 2026/2027 | Group 6

Priority key (MoSCoW): **M** = Must (needed for the demo), **S** = Should, **C** = Could.
Phase 1 (7–13 Dec 2026) delivers the Thymeleaf views for every requirement. Phase 2 (18–24 Jan 2027) delivers the full behaviour.

---

## 1. Purpose and scope

EtiqaDP is a web application that credits approved insurance and takaful payouts to a simulated eMoney wallet, and lets the customer withdraw, renew or buy a demo policy, or donate.

**In scope:** the eight modules below, three roles, a simulated bank, in-app notifications, history and reports.

**Out of scope:** real money, real bank or payment-gateway APIs, actual policy issuance, live Etiqa+ integration, SMS or email delivery, regulatory certification (BNM / RMiT). Reports are for internal prototype review only.

## 2. Actors

| Actor | Description |
|---|---|
| Customer | Policyholder. Receives payouts into a wallet and uses the funds. |
| Officer | Claims and Finance Officer. Creates payouts, reviews payouts created by another officer, checks reconciliation. |
| Admin | Manages users, roles, products, donation causes; views reports and wallet support information. |
| Mock Bank Service | Internal simulated service that processes withdrawals. |

---

## 3. Functional requirements

### M1 User Management (Omar)

| ID | Requirement | Pri |
|---|---|---|
| FR-M1-01 | A visitor can register as a Customer with name, email, phone and password. Registration always creates the **Customer** role and a zero-balance wallet. | M |
| FR-M1-02 | A user can log in and log out using email and password. Deactivated users cannot log in. | M |
| FR-M1-03 | A user can view and edit their own profile (name, phone). Email is shown read-only and cannot be changed. | M |
| FR-M1-04 | A user can change their own password (current password required). | S |
| FR-M1-05 | Admin can list, search and filter users by name, email, role and status. | M |
| FR-M1-06 | Admin can create staff accounts (Officer or Admin). | M |
| FR-M1-07 | Admin can change a user's role. Only Admin can do this. | M |
| FR-M1-08 | Admin can deactivate and reactivate a user. Records are never physically deleted. | M |
| FR-M1-09 | Every page is protected by role. A customer can only access their own records, even if the ID in the URL is changed. | M |
| FR-M1-10 | Important account actions (register, login, role change, deactivate, password change) are written to an activity history. A user sees their own activity; Admin sees all. | M |
| FR-M1-11 | Passwords are validated (minimum length and complexity) and stored hashed. | M |

### M2 Policy and Product Catalog (Omar)

| ID | Requirement | Pri |
|---|---|---|
| FR-M2-01 | Admin can add a demo insurance or takaful product (name, type, description, premium, status). | M |
| FR-M2-02 | Admin can view and edit products. | M |
| FR-M2-03 | Admin can deactivate and reactivate a product. A product used by an existing policy or request cannot be deleted. | M |
| FR-M2-04 | Customer can browse active products and open a product details page. | M |
| FR-M2-05 | Customer can list their own policies (product, premium, status, renewal date). | M |
| FR-M2-06 | Customer can open a policy details page including its history (purchases and renewals). | M |
| FR-M2-07 | The system provides seed demo customers, products and policies. | M |
| FR-M2-08 | Officers can look up a selected customer's active policies when creating a payout (used by M3). | M |
| FR-M2-09 | Premium must be positive with at most two decimals. | M |

### M3 Payout Management (Omer)

| ID | Requirement | Pri |
|---|---|---|
| FR-M3-01 | Officer can create a draft payout: customer, policy, type (Claim, Surrender, Surplus sharing, Cashback), amount, remarks. | M |
| FR-M3-02 | Officer can edit their own draft payout. | M |
| FR-M3-03 | Officer can submit a draft for review. After submission the amount, customer and policy can no longer change. | M |
| FR-M3-04 | Officer can cancel their own draft or pending payout before it is approved. | M |
| FR-M3-05 | The system validates: amount > 0 (two decimals), policy belongs to the selected customer, customer is active. | M |
| FR-M3-06 | The system records creator, created time, submitted time and status changes. | M |
| FR-M3-07 | Officer can list payouts and filter by date range, type and status (payout history). | M |
| FR-M3-08 | Officer can open a payout details page. | M |
| FR-M3-09 | Customer can list and open their own payouts and see the status. | M |

### M4 Approval and Reconciliation (Omer)

| ID | Requirement | Pri |
|---|---|---|
| FR-M4-01 | Officer sees a review queue of pending payouts **created by other officers**. | M |
| FR-M4-02 | Officer can open a decision page showing payout, customer, policy and creator. | M |
| FR-M4-03 | Officer can approve (optional note) or reject (reason required). Decision, decider and time are recorded. | M |
| FR-M4-04 | The system blocks self-approval inside the service layer, not only in the UI. | M |
| FR-M4-05 | The system blocks repeat approval. Approving twice credits the wallet once. | M |
| FR-M4-06 | Approval and wallet credit succeed together (one transaction). If either fails, the payout stays pending. | M |
| FR-M4-07 | After approval the customer is notified; after rejection the creator officer may be notified. | S |
| FR-M4-08 | Reconciliation compares each approved payout with its wallet credit by reference and amount. Result per payout: Matched, Missing credit, Amount mismatch. | M |
| FR-M4-09 | Officer can open an exception details page, add an investigation note, and recheck. | M |
| FR-M4-10 | Officer and Admin can view approval audit history (who, when, decision, reason). | M |
| FR-M4-11 | Reconciliation results can be filtered by date and status. | S |

### M5 eMoney Wallet (Najmeldeen)

| ID | Requirement | Pri |
|---|---|---|
| FR-M5-01 | A wallet with zero balance is created when a Customer registers. | M |
| FR-M5-02 | Customer sees a wallet dashboard: available balance and recent transactions, with shortcuts to Withdraw, Reinvest and Donate. | M |
| FR-M5-03 | Customer can list transactions and filter by date range, type and direction. | M |
| FR-M5-04 | Customer can open transaction details (amount, direction, date, type, reference, balance after). | M |
| FR-M5-05 | Customer can view a wallet statement for a chosen period. | M |
| FR-M5-06 | A shared **WalletService** provides credit, debit and refund. All modules use it; no module updates a balance directly. | M |
| FR-M5-07 | Every wallet transaction has a unique reference. A duplicate reference is rejected. | M |
| FR-M5-08 | The wallet rejects any debit above the available balance, including simultaneous requests. | M |
| FR-M5-09 | Admin can search wallets and open a read-only support view. | M |
| FR-M5-10 | Admin can change a wallet status (Active / Suspended). A suspended wallet blocks new debits and keeps history visible. | M |
| FR-M5-11 | Staff cannot type a new balance and cannot delete posted transactions. | M |
| FR-M5-12 | Customer can export the statement (print view or CSV). | C |

### M6 Bank Withdrawal (Najmeldeen)

| ID | Requirement | Pri |
|---|---|---|
| FR-M6-01 | Customer can add, view, edit and remove saved bank accounts (bank, account holder, account number). | M |
| FR-M6-02 | Customer can request a withdrawal by choosing a saved account and an amount. | M |
| FR-M6-03 | The system validates: account belongs to the customer, amount > 0, amount ≤ available balance, wallet active. | M |
| FR-M6-04 | The customer sees a confirmation page before the request is submitted. | M |
| FR-M6-05 | On acceptance the amount is deducted once through WalletService. | M |
| FR-M6-06 | The mock bank moves the request Pending → Processing → Completed or Failed. | M |
| FR-M6-07 | If the request fails, the amount is refunded **once**. | M |
| FR-M6-08 | The request stores a snapshot of the bank details, so later edits to the saved account do not change it. | M |
| FR-M6-09 | Customer can view withdrawal history and details with status. | M |
| FR-M6-10 | Admin can view a withdrawal report filtered by date and status. | M |
| FR-M6-11 | Admin can use a mock-bank console to advance a request or force a failure for the demo. | S |
| FR-M6-12 | A saved account used by a withdrawal is deactivated rather than deleted. | M |

### M7 Reinvestment and Renewal (Hosam)

| ID | Requirement | Pri |
|---|---|---|
| FR-M7-01 | Customer can choose an existing policy to renew, or a demo product to buy. | M |
| FR-M7-02 | The system creates a **pending** request showing the amount. No money is deducted yet. | M |
| FR-M7-03 | Customer can view, edit or cancel a pending request. | M |
| FR-M7-04 | On confirmation the system rechecks: product active, policy ownership, balance sufficient, wallet active. | M |
| FR-M7-05 | On confirmation the wallet debit and the policy create/update succeed together. | M |
| FR-M7-06 | If the balance is insufficient, a clear message is shown and the wallet is unchanged. | M |
| FR-M7-07 | Customer can view reinvestment history; completed requests are kept. | M |
| FR-M7-08 | After a renewal the policy's renewal date and history are updated. | M |

### M8 Donation and Notifications (Hosam)

| ID | Requirement | Pri |
|---|---|---|
| FR-M8-01 | Admin can add, view, edit and deactivate donation causes. | M |
| FR-M8-02 | Customer can list active causes and open a donation form. | M |
| FR-M8-03 | The system validates: cause active, amount > 0, balance sufficient, wallet active. | M |
| FR-M8-04 | The donation record and wallet debit succeed together. | M |
| FR-M8-05 | Customer can view a demo receipt and donation history. | M |
| FR-M8-06 | Admin can view a donation report filtered by date and cause. | S |
| FR-M8-07 | A shared **NotificationService** lets other modules raise notifications (payout credited, payout rejected, withdrawal completed or failed, reinvestment completed, donation made, wallet status changed, renewal approaching). | M |
| FR-M8-08 | Users see only their own notifications, with an unread count in the navbar. | M |
| FR-M8-09 | Users can mark a notification read or unread. | M |
| FR-M8-10 | Admin can view a notification log. | C |
| FR-M8-11 | Renewal reminders are generated for policies whose renewal date is within a set number of days. | S |

### Cross-cutting

| ID | Requirement | Pri |
|---|---|---|
| FR-X-01 | Each role has a home page after login (customer, officer, admin). | M |
| FR-X-02 | The navbar changes by role and shows only permitted links. | M |
| FR-X-03 | Friendly error pages for 403, 404 and 500. | M |
| FR-X-04 | After every action the user sees a success or error message. | M |
| FR-X-05 | Long lists are paginated. Every list has an empty state. | S |
| FR-X-06 | Demo seed data can be loaded on a clean database. | M |

---

## 4. Business rules

| ID | Rule |
|---|---|
| BR-01 | All amounts are in Malaysian ringgit (RM), two decimals, stored as `BigDecimal`. Amounts must be greater than zero and within a sensible upper limit. |
| BR-02 | Only `WalletService` changes a balance. |
| BR-03 | Each wallet transaction has a unique reference (for example `PAYOUT-12`, `WDR-7`, `WDR-7-REFUND`, `RNW-3`, `DON-5`). |
| BR-04 | A payout cannot be approved by its creator. A payout can be approved only once. |
| BR-05 | Approval and wallet credit are one atomic operation. |
| BR-06 | A failed withdrawal is refunded exactly once. |
| BR-07 | A pending reinvestment does not hold or deduct money. |
| BR-08 | Posted financial records (payouts, wallet transactions, withdrawals, donations) are never deleted. Use cancel or deactivate. |
| BR-09 | A customer can only see and act on their own records. |
| BR-10 | Only Admin changes roles. Public registration creates Customers only. |
| BR-11 | A suspended wallet allows viewing history and receiving credits but blocks new debits. |
| BR-12 | Submitted payout amounts do not change during review. |

### Payout status

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> PENDING_REVIEW : submit
    DRAFT --> CANCELLED : cancel
    PENDING_REVIEW --> APPROVED : approve by another officer
    PENDING_REVIEW --> REJECTED : reject with reason
    PENDING_REVIEW --> CANCELLED : cancel before decision
```

### Withdrawal status

```mermaid
stateDiagram-v2
    [*] --> PENDING : accepted and amount deducted
    PENDING --> PROCESSING : mock bank picks up
    PROCESSING --> COMPLETED : success
    PROCESSING --> FAILED : failure and refund once
```

### Reinvestment status

```mermaid
stateDiagram-v2
    [*] --> PENDING : request created without deduction
    PENDING --> COMPLETED : confirm, debit and policy update together
    PENDING --> CANCELLED : cancel
```

---

## 5. Non-functional requirements

### Security

| ID | Requirement |
|---|---|
| NFR-SEC-01 | Passwords are hashed with BCrypt. Plain passwords are never stored or logged. |
| NFR-SEC-02 | Authentication uses server-side sessions. CSRF protection is enabled for all state-changing requests. |
| NFR-SEC-03 | Authorization is enforced on the server by role (URL rules) and by ownership (service checks). Hiding a button is never the only protection. |
| NFR-SEC-04 | Output is HTML-escaped (Thymeleaf default). Database access uses JPA parameters, so SQL injection is prevented. |
| NFR-SEC-05 | No secrets, tokens or real credentials in the repository. Development credentials are for local use only. |
| NFR-SEC-06 | Error pages do not reveal stack traces or internal details. |
| NFR-SEC-07 | Sessions expire after a period of inactivity. |

### Data integrity and reliability

| ID | Requirement |
|---|---|
| NFR-DAT-01 | Money operations are ACID: approval + credit, debit + policy update, debit + donation, withdrawal + deduction each commit or roll back together. |
| NFR-DAT-02 | Two simultaneous debits can never exceed the balance (row locking on the wallet). |
| NFR-DAT-03 | A unique constraint on the wallet transaction reference prevents duplicate postings. |
| NFR-DAT-04 | The wallet balance always equals the sum of its posted transactions. |
| NFR-DAT-05 | Money is `BigDecimal` with scale 2, never `double` or `float`. |
| NFR-DAT-06 | Referential integrity is enforced with foreign keys. Used products and accounts are deactivated, not deleted. |

### Auditability

| ID | Requirement |
|---|---|
| NFR-AUD-01 | Security and financial actions record who, what, when, and the outcome. |
| NFR-AUD-02 | Audit and history records cannot be edited or deleted through the application. |

### Usability

| ID | Requirement |
|---|---|
| NFR-USE-01 | One consistent layout, navigation, colours (Etiqa yellow and ink; red only for danger meaning) and message style across all modules. |
| NFR-USE-02 | Forms show field-level validation messages and keep the user's input after an error. |
| NFR-USE-03 | Destructive or financial actions (cancel, withdraw, donate, confirm) ask for confirmation. |
| NFR-USE-04 | Pages are responsive and usable on laptop and phone widths (Bootstrap 5). |
| NFR-USE-05 | Money is shown as `RM 1,234.50`. Dates use one format. Time zone is Asia/Kuala_Lumpur. |
| NFR-USE-06 | Basic accessibility: labelled form fields, sufficient colour contrast, keyboard-reachable controls. |
| NFR-USE-07 | UI language is English. |

### Performance

| ID | Requirement |
|---|---|
| NFR-PER-01 | With the demo data, normal pages respond in under 2 seconds on a typical laptop. |
| NFR-PER-02 | Lists above 20 rows are paginated. |

### Maintainability and testability

| ID | Requirement |
|---|---|
| NFR-MNT-01 | Layered architecture: Controller → Service → Repository. Business rules live in services only. |
| NFR-MNT-02 | Each module owns its own package. Modules call each other through service interfaces, not through other modules' repositories. |
| NFR-MNT-03 | The code follows CONTRIBUTING.md (branches, commit format, reviews). |
| NFR-MNT-04 | Shared tests cover: duplicate approval, self-approval, overspending (including concurrent), failed withdrawal refund, and customer access to another customer's record. |
| NFR-MNT-05 | Each member can explain the Controller, Service and Repository of their own modules. |

### Portability and compatibility

| ID | Requirement |
|---|---|
| NFR-POR-01 | Runs on Windows (the team's platform), Linux and macOS with JDK 17+ and MySQL 8, started with `.\mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` elsewhere. |
| NFR-POR-02 | Works in current Chrome, Firefox and Edge. |
| NFR-POR-03 | A clean clone plus the documented setup is enough to run the project. |

---

## 6. Constraints and assumptions

**Constraints (from the project briefing)**
- Spring MVC is required (Spring Boot allowed).
- At least two different roles, at least eight modules, two modules per member.
- Views use JSP or Thymeleaf. We use Thymeleaf.
- Task board with To Do / In Progress / Done (GitHub Projects).
- Phase 1 demo 7–13 Dec 2026, Phase 2 demo 18–24 Jan 2027.

**Assumptions**
- Customers, products and policies come from demo seed data.
- The bank is a mock service. The currency is MYR.
- Notifications are in-app only.
- The system is single-tenant and runs locally or on one server.

---

## 7. Shared acceptance scenarios

| # | Scenario | Expected result |
|---|---|---|
| A1 | Officer 1 creates and submits a RM200 payout; Officer 2 approves | Payout APPROVED, wallet +RM200, one wallet transaction `PAYOUT-<id>` |
| A2 | Officer 1 tries to approve their own payout | Rejected with a clear message; payout unchanged |
| A3 | Officer 2 double-clicks Approve | Wallet credited once |
| A4 | Wallet credit fails during approval | Payout stays PENDING_REVIEW, no partial change |
| A5 | Customer withdraws RM50 from RM200, mock bank completes | Balance RM150, withdrawal COMPLETED |
| A6 | Withdrawal fails | RM50 refunded once, balance back to RM200 |
| A7 | Customer requests more than the balance | Rejected with a clear message, wallet unchanged |
| A8 | Two simultaneous withdrawals that together exceed the balance | At most one succeeds; balance never negative |
| A9 | Customer renews a RM100 policy with RM150 | Balance RM50, policy renewed, history updated |
| A10 | Customer donates RM10 to an active cause | Balance RM40, receipt shown |
| A11 | Customer edits the ID in the URL to another customer's record | Not found (404); the record is not revealed |
| A12 | Public registration attempts to submit a role field | Account is created as Customer only |
| A13 | Reconciliation after A1 | Payout and credit shown as Matched |
| A14 | Pending reinvestment is cancelled | No money moved |

---

## 8. Traceability

| Rubric element (Phase 2) | Where it is satisfied |
|---|---|
| Model: DAO, database | Entities and repositories per module (architecture.md, section 6) |
| View: JSP/Thymeleaf, CSS, Bootstrap | Pages in pages.md; shared layout |
| Controller: CRUD | FR-Mx create / read / update / deactivate requirements |
| Personalization and authorization (session / filter) | FR-M1-09, NFR-SEC-02, NFR-SEC-03, BR-09, BR-10 |
| Reporting (transaction, history) | FR-M2-06, FR-M3-07, FR-M4-10, FR-M5-03/05, FR-M6-09/10, FR-M7-07, FR-M8-05/06 |
