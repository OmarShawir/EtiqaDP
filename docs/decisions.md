# Decisions to confirm (reply "agree" or a change)

Seven open decisions from `architecture.md` section 12, with the implemented default. If nobody objects by the team meeting, the default stands and goes into the code.

| # | Decision | Default (already in the starter) | Why |
|---|---|---|---|
| 1 | Mock bank failure rule | An account number ending in `0000` always fails; every other account succeeds. The Admin mock-bank console (PG-67) can also force a failure. | Makes the "failed withdrawal gets refunded" demo reliable and repeatable. |
| 2 | Withdrawal limits | Minimum RM 1.00, maximum equals the balance (same as DESIGN.md PG-62). | Simple rule, easy to test. |
| 3 | Officer notifications | The officer who created a payout is notified when it is approved or rejected. | Closes the loop for the creator. |
| 4 | Statement export | Print view in Phase 2. CSV only if time allows. | Print view is enough for the rubric. |
| 5 | Registration fields | Name, email, phone, password (+ confirm). Role is never chosen by the user. | Stops self-made admins. |
| 6 | Customer selection by officers | Searchable list on the payout form. | Officers do not memorise IDs. |
| 7 | Renewal reminder window | 30 days before the renewal date. | Matches DESIGN.md "Due soon" badge. |

Extra rules already implemented in `WalletService` (please confirm too):
- **A suspended wallet cannot be debited**, but it can still receive credits (an approved payout is not lost).
- Money amounts must be greater than zero with at most 2 decimals.
- Every posting has a unique reference (`PAYOUT-{id}`, `WDR-{id}`, `WDR-{id}-REFUND`, `RNW-{id}`, `DON-{id}`). Posting the same reference twice is refused, which makes double approval and double refund impossible.

Enum names are fixed by `architecture.md` section 6. In particular a payout waiting for approval is `PENDING_REVIEW` (not SUBMITTED).

## Decisions already applied to the docs

| Topic | Decision |
|---|---|
| Another customer's record (ID changed in the URL) | **404**, not 403, so the app does not reveal that the record exists (DESIGN.md A10). 403 is only for a page the role may not open. |
| Brand colours | Etiqa yellow and ink only. Red is used only for danger meaning (errors, failed, debit). No UTM maroon accents. |
| Visual style | The **glass** style (DESIGN.md Part D) is the current look and replaces the flat background and no-shadow card rules in Part A. |
| Draft payouts | A draft is **cancelled**, never deleted (BR-08). PG-32 has "Cancel draft", not "Delete draft". |
| Payout list and details (PG-30, PG-33) | Officer only. Admin views approval history and reconciliation (PG-42, PG-43). |
| Failed withdrawal | Status stays `FAILED`; the refund is a wallet transaction (`WITHDRAWAL_REFUND`), not a withdrawal status. |
| Seed opening balances | Use transaction type `OPENING_BALANCE`, so reconciliation never confuses them with payout credits. |
| Enum columns | Stored as `VARCHAR` (`@JdbcTypeCode(SqlTypes.VARCHAR)`), so adding an enum value never breaks an existing database. |
