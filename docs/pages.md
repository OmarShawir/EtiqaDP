# EtiqaDP — Page Inventory and Navigation

SCSE 3203 Special Topics | Semester 1 2026/2027 | Group 6

This is the complete list of pages. **No page is designed or built until this list is agreed.** After agreement, each owner designs and builds their own pages in `templates/<module>/`.

Roles: **Public** (not logged in), **Customer**, **Officer**, **Admin**, **Any** (any logged-in user).
Routes use a role prefix so security rules are simple: `/customer/**`, `/officer/**`, `/admin/**`.

---

## 1. Page list

### Common and entry pages

| ID | Page | Route | Access | Owner | Main elements |
|---|---|---|---|---|---|
| PG-01 | Landing page | `/` | Public | Omar | Project name, short description, Login and Register buttons |
| PG-02 | Login | `/login` | Public | Omar | Email, password, error message, link to Register |
| PG-03 | Register | `/register` | Public | Omar | Name, email, phone, password, confirm password |
| PG-04 | Customer home | `/customer/home` | Customer | Hosam | Balance card, quick actions (Withdraw, Reinvest, Donate), upcoming renewals, recent notifications |
| PG-05 | Officer home | `/officer/home` | Officer | Omer | Pending reviews count, my drafts, reconciliation exceptions count |
| PG-06 | Admin home | `/admin/home` | Admin | Omar | Counts: users, wallets, withdrawals, causes; shortcuts |
| PG-07 | Error pages | `/error` (403, 404, 500) | Any | Omar | Friendly message, back-to-home button |

### M1 User Management — Omar

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-10 | My profile | `/profile` | Any | Name, email, phone, role, edit and change-password links |
| PG-11 | Edit profile | `/profile/edit` | Any | Name and phone form |
| PG-12 | Change password | `/profile/password` | Any | Current, new, confirm password |
| PG-13 | My activity | `/profile/activity` | Any | Table of own account actions |
| PG-14 | Users | `/admin/users` | Admin | Search, role and status filters, user table, pagination |
| PG-15 | Create staff | `/admin/users/new` | Admin | Name, email, role (Officer/Admin), temporary password |
| PG-16 | User details | `/admin/users/{id}` | Admin | Details, change role, activate / deactivate |
| PG-17 | Audit log | `/admin/audit` | Admin | Filter by user, action and date; table |

### M2 Policy and Product Catalog — Omar

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-20 | Product catalog | `/customer/products` | Customer | Cards of active products with premium |
| PG-21 | Product details | `/customer/products/{id}` | Customer | Description, premium, Buy / Renew button (leads to M7) |
| PG-22 | My policies | `/customer/policies` | Customer | Table: policy, premium, status, renewal date |
| PG-23 | Policy details | `/customer/policies/{id}` | Customer | Policy info, renewal date, history of purchases and renewals, Renew button |
| PG-24 | Manage products | `/admin/products` | Admin | Product table, status filter, Add button |
| PG-25 | Add product | `/admin/products/new` | Admin | Name, type, description, premium form |
| PG-26 | Edit product | `/admin/products/{id}/edit` | Admin | Same form; activate / deactivate |

### M3 Payout Management — Omer

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-30 | Payouts | `/officer/payouts` | Officer | Filters (date, type, status), table, pagination, New button (this is the payout history) |
| PG-31 | Create payout | `/officer/payouts/new` | Officer | Customer, policy (loaded by customer), type, amount, remarks; Save draft, Submit |
| PG-32 | Edit draft | `/officer/payouts/{id}/edit` | Officer | Same form; only for own drafts |
| PG-33 | Payout details | `/officer/payouts/{id}` | Officer | All fields, status timeline, Cancel button |
| PG-34 | My payouts | `/customer/payouts` | Customer | Own payouts with status |
| PG-35 | My payout details | `/customer/payouts/{id}` | Customer | Amount, type, status, decision date |

### M4 Approval and Reconciliation — Omer

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-40 | Review queue | `/officer/approvals` | Officer | Pending payouts created by other officers |
| PG-41 | Decision | `/officer/approvals/{id}` | Officer | Payout summary, Approve, Reject (reason required) |
| PG-42 | Approval history | `/officer/approvals/history` | Officer, Admin (view) | Who decided, when, decision, reason |
| PG-43 | Reconciliation | `/officer/reconciliation` | Officer, Admin (view) | Run check, results table (Matched / Missing / Mismatch), filters |
| PG-44 | Exception details | `/officer/reconciliation/{id}` | Officer | Payout vs wallet credit side by side, notes, Recheck |

### M5 eMoney Wallet — Najmeldeen

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-50 | Wallet dashboard | `/customer/wallet` | Customer | Balance, recent transactions, Withdraw / Reinvest / Donate buttons |
| PG-51 | Transactions | `/customer/wallet/transactions` | Customer | Filters (date, type, direction), table, pagination |
| PG-52 | Transaction details | `/customer/wallet/transactions/{id}` | Customer | Amount, direction, date, type, reference, balance after |
| PG-53 | Statement | `/customer/wallet/statement` | Customer | Period selector, opening and closing balance, rows, Print |
| PG-54 | Wallet support | `/admin/wallets` | Admin | Search by customer, balance, status |
| PG-55 | Wallet support details | `/admin/wallets/{id}` | Admin | Read-only transactions, status change (Active / Suspended) |

### M6 Bank Withdrawal — Najmeldeen

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-60 | Bank accounts | `/customer/bank-accounts` | Customer | Saved accounts, Add, Edit, Remove |
| PG-61 | Add / edit account | `/customer/bank-accounts/new`, `/{id}/edit` | Customer | Bank, holder name, account number |
| PG-62 | Withdraw | `/customer/withdrawals/new` | Customer | Available balance, account selector, amount |
| PG-63 | Confirm withdrawal | `/customer/withdrawals/confirm` | Customer | Summary and Confirm / Back |
| PG-64 | Withdrawal history | `/customer/withdrawals` | Customer | Table with status badge |
| PG-65 | Withdrawal details | `/customer/withdrawals/{id}` | Customer | Status timeline (Pending → Processing → Completed / Failed), refund note |
| PG-66 | Withdrawal report | `/admin/withdrawals` | Admin | Filters (date, status), table, totals |
| PG-67 | Mock bank console | `/admin/mock-bank` | Admin | Pending requests with Process now / Force fail (demo helper) |

### M7 Reinvestment and Renewal — Hosam

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-70 | Renew or buy | `/customer/reinvest/new` | Customer | Choose own policy to renew, or a demo product; amount preview |
| PG-71 | Review request | `/customer/reinvest/{id}` | Customer | Amount, balance, remaining balance; Confirm, Edit, Cancel |
| PG-72 | Reinvestment history | `/customer/reinvest` | Customer | Table of requests with status |

### M8 Donation and Notifications — Hosam

| ID | Page | Route | Access | Main elements |
|---|---|---|---|---|
| PG-80 | Manage causes | `/admin/causes` | Admin | Cause table, status filter, Add |
| PG-81 | Add / edit cause | `/admin/causes/new`, `/{id}/edit` | Admin | Name, description, status |
| PG-82 | Donate | `/customer/donate` | Customer | Active causes list |
| PG-83 | Donation form | `/customer/donate/{causeId}` | Customer | Amount, balance, confirm |
| PG-84 | Donation receipt | `/customer/donations/{id}` | Customer | Demo receipt with reference, date, amount |
| PG-85 | Donation history | `/customer/donations` | Customer | Table of donations |
| PG-86 | Donation report | `/admin/donations` | Admin | Filters (date, cause), totals |
| PG-87 | Notifications | `/notifications` | Any | List, unread highlight, mark read / unread |
| PG-88 | Notification log | `/admin/notifications` | Admin | Counts and log by type and date |

**Total: 59 pages** (7 common, 8 M1, 7 M2, 6 M3, 5 M4, 6 M5, 8 M6, 3 M7, 9 M8, with owners as listed).

---

## 2. Shared layout components

Built once by the Team Leader in `templates/layout/` and `templates/fragments/`. Everyone reuses them.

| Component | Purpose |
|---|---|
| `base` layout | `<head>`, CSS/JS, navbar, flash messages, footer |
| Navbar (per role) | Customer, Officer and Admin menus; notification bell with unread count; user menu |
| Flash messages | Success, error and warning banners |
| Pagination | Reusable page selector |
| Status badge | Colour-coded badge for payout, withdrawal, reinvestment and wallet status |
| Money display | Formats amounts as `RM 1,234.50` |
| Confirm modal | Confirmation for cancel, withdraw, donate and confirm actions |
| Empty state | "Nothing here yet" block for empty lists |
| Form field | Label, input and error message with consistent style |

## 3. Navigation by role

**Customer**
`Home` · `Wallet` (dashboard, transactions, statement) · `Payouts` · `Policies` (policies, products) · `Withdraw` (bank accounts, withdraw, history) · `Reinvest` · `Donate` (causes, donations) · `Notifications` · `Profile`

**Officer**
`Home` · `Payouts` · `Approvals` (queue, history) · `Reconciliation` · `Notifications` · `Profile`

**Admin**
`Home` · `Users` · `Audit log` · `Products` · `Wallets` · `Withdrawals` (report, mock bank) · `Causes` · `Donations` · `Notifications log` · `Approvals and reconciliation (view)` · `Profile`

## 4. Main user flows (what must connect in the demo)

1. **Payout to wallet:** Officer 1 creates payout (PG-31) → submits → Officer 2 opens queue (PG-40) → approves (PG-41) → Customer sees payout (PG-34) and wallet credit (PG-50) → notification (PG-87).
2. **Withdraw:** PG-50 → PG-62 → PG-63 → PG-65 (status changes) → balance updates; failed case refunds.
3. **Renew:** PG-23 or PG-70 → PG-71 confirm → PG-23 shows renewed policy → PG-51 shows debit.
4. **Donate:** PG-82 → PG-83 → PG-84 receipt → PG-85 history.
5. **Admin:** PG-14 / PG-16 manage users and roles; PG-24 products; PG-80 causes; PG-55 wallet support.
6. **Reconciliation:** PG-43 results → PG-44 exception details → note and recheck.

## 5. Rules for every page

- Uses the shared layout and navbar. Navbar shows only links the role may open.
- Lists have filters (where listed), pagination and an **empty state**.
- Forms show field errors, keep the entered values, and show a success or error message after saving.
- Money uses the shared money display; statuses use the shared badge.
- Financial and destructive actions ask for confirmation.
- A page opened by the wrong role returns the 403 page.
- Phase 1: every page above exists and is reachable through navigation, with realistic sample data. Phase 2: real behaviour.
