# EtiqaDP — Etiqa Digital Payout

SCSE 3203 Special Topics | Semester 1 2026/2027 | Faculty of Computing, Universiti Teknologi Malaysia (UTM) | **Group 6**

EtiqaDP is a web application that manages customer payouts through a **simulated eMoney wallet**. It is based on the *Etiqa Digital Payout (via eMoney)* case study from SCSE 2123 Software Requirements Engineering.

> **Academic prototype.** All money, bank transfers, policies and notifications are simulated. There is no real payment, no production bank API, no real policy issuance and no live Etiqa+ integration. Reports support internal prototype review and make no regulatory claim.

> **Current phase: Phase 1 (7 - 13 Dec 2026) is front-end only.** Each member builds the Thymeleaf pages of their two modules on the shared layout, reachable from the navbar, filled with realistic **sample data** (hard-coded in the controller is fine). Phase 1 does **not** require entities, repositories, services, validation logic or new tests. That is Phase 2 work. See [Delivery plan](#10-delivery-plan) and the Definition of Done in [CONTRIBUTING.md](CONTRIBUTING.md#10-definition-of-done).

---

## 1. Problem and solution

The case study describes delayed bank-transfer payouts, payout records spread across systems, manual reconciliation, and little customer visibility of funds.

EtiqaDP demonstrates one central workflow:

```
Officer creates payout -> another Officer approves -> Wallet is credited once
        -> Customer chooses: Withdraw | Renew / Reinvest | Donate
```

### Objectives

1. Bring claims, surrender, surplus-sharing and cashback payouts into one application.
2. Credit an approved payout to the customer wallet **once**, and show its status and history.
3. Let customers withdraw, reinvest in protection, or donate from their available balance.
4. Support staff review, reconciliation and audit history with clear access permissions.

---

## 2. Team and module ownership

| Member | Modules |
|---|---|
| Omar Nasreldin (Team Leader) | **M1** User Management, **M2** Policy and Product Catalog |
| Omer Hayder | **M3** Payout Management, **M4** Approval and Reconciliation |
| Najmeldeen Mohamed | **M5** eMoney Wallet, **M6** Bank Withdrawal |
| Hosam Sayed | **M7** Reinvestment and Renewal, **M8** Donation and Notifications |

## 3. User roles

| Role | Can do |
|---|---|
| **Customer** | Manage own profile, policies, wallet, bank accounts, requests and notifications. Sees only own records. |
| **Claims and Finance Officer** | Create and submit payouts; review payouts created by *another* officer; check reconciliation results. |
| **Admin** | Manage users, roles, products and donation causes; view authorised reports and wallet support information. |

---

## 4. Modules at a glance

| # | Module | Main features | Key rules |
|---|---|---|---|
| M1 | User Management | Register, login, logout, profile; Admin creates staff, assigns roles, deactivates users | Public registration creates a Customer only; only Admin changes roles; password hashing; role and ownership checks |
| M2 | Policy and Product Catalog | Admin add/edit/deactivate products; Customer browses products and views own policies | Positive premium; products referenced by policies are kept; initial policies come from seed data |
| M3 | Payout Management | Create/edit draft payouts, submit for review, cancel before approval, track status | Positive amount; policy must belong to selected customer; creator recorded; submitted amount cannot change |
| M4 | Approval and Reconciliation | Approve/reject with reason; reconciliation of payouts vs wallet credits | No self-approval; no repeat approval; approval and wallet credit succeed together or payout stays pending |
| M5 | eMoney Wallet | Balance, transaction details, filtered statement, admin wallet support | All money changes go through `WalletService`; reject overspending and duplicates; staff cannot type a balance or delete posted transactions |
| M6 | Bank Withdrawal | Saved bank accounts; withdrawal request; mock bank status Pending -> Processing -> Completed/Failed | Validate ownership, amount and funds; deduct once on accept, refund once on failure; keep submitted bank details with the request |
| M7 | Reinvestment and Renewal | Renew a policy or buy a demo product from the wallet; edit/cancel pending request | Pending requests do not deduct money; on confirmation recheck product, ownership and balance; payment and policy update succeed together |
| M8 | Donation and Notifications | Admin manages causes; Customer donates, views demo receipt and history; in-app notifications | Cause must be active; donation and debit recorded together; users see only own notifications |

---

## 5. Technology stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot (Spring MVC), Maven |
| Language | Java 17 |
| Views | Thymeleaf, Bootstrap 5 |
| Persistence | Spring Data JPA (Hibernate), MySQL |
| Security | Spring Security (sessions, role and ownership checks) |
| Project management | GitHub Projects (To Do / In Progress / Done) |

Architecture is layered: **Controller** (requests and navigation) -> **Service** (business rules) -> **Repository** (database access).

---

## 6. Getting started

The team develops on **Windows**. Commands are given for **PowerShell** first; Git Bash, Linux and macOS use the same commands with `./mvnw` instead of `.\mvnw.cmd`. Maven does not need to be installed: the project ships the Maven Wrapper.

### Prerequisites

| Tool | Windows install notes | Check |
|---|---|---|
| JDK 17 or newer | Eclipse Temurin 17 (MSI). In the installer, enable **Set JAVA_HOME variable**. | `java -version` |
| MySQL 8 | MySQL Installer: choose **MySQL Server** and **MySQL Workbench**. Note the root password. The server runs as the Windows service `MySQL80`. | Workbench connects to `localhost:3306` |
| Git | Git for Windows (includes Git Bash). | `git --version` |

Open a **new** terminal after installing, so `java` and `JAVA_HOME` are picked up.

One-time Git setting on Windows (keeps line endings consistent):

```powershell
git config --global core.autocrlf true
```

### 1) Clone

```powershell
git clone https://github.com/OmarShawir/EtiqaDP.git
cd EtiqaDP
```

Always run project commands from this folder (the one that contains `pom.xml`).

### 2) Create the local database user

Open **MySQL Workbench** (connect as `root`) or the **MySQL 8.0 Command Line Client** from the Start menu. On Linux use `sudo mysql`. Then run:

```sql
CREATE DATABASE IF NOT EXISTS etiqadp;
CREATE USER IF NOT EXISTS 'etiqa'@'localhost' IDENTIFIED BY 'etiqa123';
GRANT ALL PRIVILEGES ON etiqadp.* TO 'etiqa'@'localhost';
FLUSH PRIVILEGES;
```

These credentials are for **local development only**. If you use different ones, set them in the same terminal before running:

```powershell
$env:DB_USER = "myuser"
$env:DB_PASS = "mypassword"
```

(Git Bash / Linux / macOS: `export DB_USER=myuser DB_PASS=mypassword`.)

### 3) Run

| PowerShell (Windows) | Git Bash / Linux / macOS |
|---|---|
| `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

The first run downloads Maven and the dependencies, so it takes a few minutes. When you see `Started DpApplication`, open <http://localhost:8080>. The living component style guide is at <http://localhost:8080/styleguide>. Stop the app with `Ctrl+C`.

### 4) Log in with a demo account (development only)

Created automatically when the database is empty. Password for all: `Etiqa@2026`

| Email | Role |
|---|---|
| `admin@etiqadp.test` | Admin |
| `officer1@etiqadp.test` / `officer2@etiqadp.test` | Officer |
| `aisha@etiqadp.test` (RM 1,250.00), `daniel@etiqadp.test` (RM 300.00), `mei.ling@etiqadp.test` (RM 0.00) | Customer |

Tip: use a normal window and a private window to be logged in as two users at once.

### 5) Run the tests

| PowerShell (Windows) | Git Bash / Linux / macOS |
|---|---|
| `.\mvnw.cmd test` | `./mvnw test` |

Tests use an in-memory H2 database (profile `test`), never your MySQL data. MySQL does not need to be running.

### Reset the local database

If the schema gets into a bad state, or after a shared entity or enum changes, run this in Workbench (or the MySQL client), then start the app again so it recreates the tables and re-runs the seeder:

```sql
DROP DATABASE etiqadp;
```

### Troubleshooting

| Symptom | Cause / fix |
|---|---|
| `java` is not recognized / `JAVA_HOME not found` | JDK not installed or `JAVA_HOME` not set. Reinstall Temurin with **Set JAVA_HOME**, then open a new terminal. |
| `Communications link failure` / `Connection refused` | MySQL is not running. Windows: open **Services**, start `MySQL80` (or run `net start MySQL80` in an Administrator terminal). Linux: `sudo systemctl start mysql`. |
| `Access denied for user` | The `etiqa` user was not created (step 2), or `DB_USER` / `DB_PASS` are wrong. |
| `Port 8080 already in use` | Windows: `netstat -ano \| findstr :8080`, then `taskkill /PID <pid> /F`. Or run on another port: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"`. |
| `not a git repository` / `no POM in this directory` | Wrong folder. `cd` into the cloned folder that contains `pom.xml`. |
| `LF will be replaced by CRLF` warnings | Harmless. Set `core.autocrlf true` (see Prerequisites). |

---

## 7. Project structure

```
src/main/java/com/etiqa/dp/
  common/        config (security, seed data, navbar model), exceptions, security helpers
  web/           landing, login, register, role homes, error pages, styleguide
  user/          M1
  audit/         M1  AuditService (shared)
  catalog/       M2
  payout/        M3
  approval/      M4
  wallet/        M5  WalletService (shared)
  withdrawal/    M6
  reinvest/      M7
  donation/      M8
  notification/  M8  NotificationService (shared)
     feature modules: controller/  service/  repository/  model/  dto/
     shared services (audit/, notification/): flat package

src/main/resources/
  templates/     Thymeleaf views (shared layout + one folder per module)
  static/        CSS, JS, images
  application.properties

src/test/        tests mirrored by module (H2, profile "test")
docs/            requirements, pages, architecture, design, decisions, demo script
.github/         CI workflow, PR template, CODEOWNERS
scripts/         one-time GitHub setup
```

---

## 8. Core design rules

These rules are shared by all modules and are tested in the demo.

1. **One place changes money.** Every credit, debit and refund goes through `WalletService`. No module updates a balance directly.
2. **Every money operation has a unique reference**, so duplicates are rejected.
3. **No overspending**, including two simultaneous requests (database transactions and locking).
4. **Approval is atomic.** Payout approval and wallet credit succeed together; on failure the payout stays pending. Approving twice credits once.
5. **No self-approval.** The officer who created a payout cannot approve it (enforced in the service, not only by hiding a button).
6. **Failed withdrawal refunds once.**
7. **Posted financial records are never deleted.** Use cancel or deactivate where appropriate; keep history.
8. **Customers only see their own data**, even if they change an ID in the URL.
9. **Public registration creates a Customer and a wallet.** Only Admin assigns roles.
10. **Notifications are a shared service.** Modules raise events; M8 owns the screens.

### Core entities

`User`, `Product`, `Policy`, `Payout`, `WalletAccount`, `WalletTransaction`, `BankAccount`, `WithdrawalRequest`, `Reinvestment`, `DonationCause`, `Donation`, `Notification`, `AuditLog`.

---

## 9. Demo scenario (used across modules)

| Step | Action | Wallet |
|---|---|---|
| 1 | Officer 1 creates a RM200 cashback payout; Officer 2 approves | RM200 |
| 2 | Customer withdraws RM50 (completed) | RM150 |
| 3 | Customer renews a demo policy for RM100 | RM50 |
| 4 | Customer donates RM10 | RM40 |

Failed-withdrawal alternative: a RM50 withdrawal fails and the RM50 is refunded once (balance back to RM200).

---

## 10. Delivery plan

| Period | Work |
|---|---|
| 6 Nov - 6 Dec 2026 | Proposal, repository, task board, database design, shared services |
| 7 - 13 Dec 2026 | **Phase 1: Progress Demo** — front-end only: Thymeleaf pages for all modules with sample data, integrated navigation; each member demonstrates both modules |
| 14 Dec 2026 - 3 Jan 2027 | Backend, CRUD, authorization, reports, cross-module integration |
| 4 - 17 Jan 2027 | Testing (valid and invalid input), fixes, rehearsal |
| 18 - 24 Jan 2027 | **Phase 2: Final Demo** |

### What each member must be able to show (Phase 1)

For each of their modules: every page listed for it in [`docs/pages.md`](docs/pages.md) opens from the navbar for the right role, uses the shared layout and fragments, and shows realistic sample data, including the empty state and one form with its error display. Buttons may lead to the next page without saving anything.

### What each member must be able to show (Phase 2)

For each of their modules: **Model** (entity, repository, database), **View** (Thymeleaf, CSS, Bootstrap), **Controller** (CRUD), **Personalization and Authorization** (session / filter), and **Reporting** (transactions, history). Be ready to explain the Controller, Service and Repository roles in your own code, with one valid case and one invalid-input case.

---

## 11. Contributing

All work follows [CONTRIBUTING.md](CONTRIBUTING.md): branch naming, commit message format, pull requests and review rules. Please read it before your first commit.

## 12. References

- Etiqa-UTM FC Case Study Description (sections 2, 3 and 5)
- SCSE 3203 Project Briefing, Semester 1 2026/2027
- SCSE 3203 Project Rubric, Phase 1 and Phase 2
- Project documentation: [`docs/requirements.md`](docs/requirements.md), [`docs/pages.md`](docs/pages.md), [`docs/architecture.md`](docs/architecture.md), [`docs/DESIGN.md`](docs/DESIGN.md), [`docs/decisions.md`](docs/decisions.md), [`docs/demo-script.md`](docs/demo-script.md)
