# Demo script

Use the seeded accounts. Password for all: `Etiqa@2026`.

| Account | Role | Notes |
|---|---|---|
| `officer1@etiqadp.test` | Officer | creates payouts |
| `officer2@etiqadp.test` | Officer | approves payouts |
| `aisha@etiqadp.test` | Customer | wallet RM 1,250.00 |
| `daniel@etiqadp.test` | Customer | wallet RM 300.00 |
| `mei.ling@etiqadp.test` | Customer | wallet RM 0.00 |
| `admin@etiqadp.test` | Admin | |

Use two browsers (or one normal + one private window) so two people can be logged in at once.

## Flow 1: Payout to wallet (the main story, 3 minutes)
1. Officer 1 logs in, opens **Payouts > New payout**, picks Mei Ling, a policy, type Claim, amount RM 200.00, clicks **Submit for approval**.
2. Officer 1 opens **Approvals**: their own payout is not in the queue. Opening its decision page directly (`/officer/approvals/{id}`) is refused: "You can't approve your own payout."
3. Officer 2 logs in, opens **Approvals**, reviews it, clicks **Approve**, confirms.
4. Mei Ling logs in: balance RM 200.00, payout shows Approved, notification appears.
5. Refresh or press Approve again: no second credit (the wallet shows one transaction).

## Flow 2: Withdraw
1. Aisha adds a bank account, withdraws RM 100.00, confirms.
2. Status moves Pending, Processing, Completed (or use the Admin mock-bank console).
3. Failure case: Daniel adds an account ending `0000`, withdraws RM 50.00. It fails and RM 50.00 returns exactly once.

## Flow 3: Renew a policy
Aisha opens a policy due soon, clicks Renew, confirms. Wallet shows a debit, the policy shows renewed.

## Flow 4: Donate
Daniel opens Donate, picks a cause, donates RM 20.00, sees the receipt and history.

## Flow 5: Admin
Admin creates a staff user, changes a role, suspends a wallet (debit now refused), checks the audit log.

## Flow 6: Reconciliation
Officer runs the check: approved payouts match wallet credits. Show an exception and its details.

## Before each demo
- [ ] Fresh database (`DROP DATABASE etiqadp;` in MySQL Workbench, then start the app so the seeder runs)
- [ ] `.\mvnw.cmd test` passes (Git Bash: `./mvnw test`)
- [ ] Run scenarios A1-A14 from `requirements.md`
- [ ] Both browsers ready, one logged in per role
