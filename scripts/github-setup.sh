#!/usr/bin/env bash
# One-time GitHub setup for the Team Leader. Needs the GitHub CLI logged in:  gh auth login
# Usage:  ./scripts/github-setup.sh   (on Windows run it from Git Bash, not PowerShell)
# Run it only after the starter PRs are merged: it switches the repo to squash-merge only.
set -euo pipefail
REPO="OmarShawir/EtiqaDP"

echo "== Labels =="
for l in "M1 User:1D76DB" "M2 Catalog:0E8A16" "M3 Payout:FBCA04" "M4 Approval:D93F0B" "M5 Wallet:5319E7" \
         "M6 Withdrawal:0052CC" "M7 Reinvest:C2E0C6" "M8 Donation:F9D0C4" "phase-1:BFDADC" "phase-2:BFD4F2" "bug:B60205" "docs:C5DEF5"; do
  name="${l%%:*}"; color="${l##*:}"
  gh label create "$name" --color "$color" --repo "$REPO" --force >/dev/null
done

echo "== Branch protection on main (PR + 1 review + CI must pass) =="
gh api -X PUT "repos/$REPO/branches/main/protection" --input - <<JSON
{
  "required_status_checks": { "strict": true, "contexts": ["test"] },
  "enforce_admins": false,
  "required_pull_request_reviews": { "required_approving_review_count": 1 },
  "restrictions": null,
  "allow_force_pushes": false,
  "allow_deletions": false
}
JSON

echo "== Squash-merge only, delete branches after merge =="
gh api -X PATCH "repos/$REPO" -f allow_squash_merge=true -f allow_merge_commit=false \
  -f allow_rebase_merge=false -f delete_branch_on_merge=true >/dev/null

echo "== Issues: one per module and phase =="
mk() { gh issue create --repo "$REPO" --title "$1" --label "$2" --body "$3" >/dev/null; echo "  $1"; }
mk "M1 User Management: pages PG-10..PG-17 (Phase 1)"            "M1 User,phase-1"   "Owner: Omar. Spec: docs/DESIGN.md B1."
mk "M2 Policy and Product Catalog: pages PG-20..PG-26 (Phase 1)"  "M2 Catalog,phase-1" "Owner: Omar. Spec: docs/DESIGN.md B2."
mk "M3 Payout Management: pages PG-30..PG-35 (Phase 1)"          "M3 Payout,phase-1" "Owner: Omer. Spec: docs/DESIGN.md B3."
mk "M4 Approval and Reconciliation: pages PG-40..PG-44 (Phase 1)" "M4 Approval,phase-1" "Owner: Omer. Spec: docs/DESIGN.md B4."
mk "M5 eMoney Wallet: pages PG-50..PG-55 (Phase 1)"              "M5 Wallet,phase-1" "Owner: Najmeldeen. Spec: docs/DESIGN.md B5. WalletService is already implemented; build pages on it."
mk "M6 Bank Withdrawal: pages PG-60..PG-67 (Phase 1)"            "M6 Withdrawal,phase-1" "Owner: Najmeldeen. Spec: docs/DESIGN.md B6."
mk "M7 Reinvestment and Renewal: pages PG-70..PG-72 (Phase 1)"   "M7 Reinvest,phase-1" "Owner: Hosam. Spec: docs/DESIGN.md B7."
mk "M8 Donation and Notifications: pages PG-80..PG-88 (Phase 1)" "M8 Donation,phase-1" "Owner: Hosam. Spec: docs/DESIGN.md B8."
mk "Phase 2: approval credits wallet (payout to wallet flow)"    "M4 Approval,phase-2" "ApprovalService.approve -> WalletService.credit in one transaction. See architecture.md section 5."
mk "Phase 2: withdrawal, mock bank and refund"                   "M6 Withdrawal,phase-2" "See architecture.md section 8."
echo "Done. Next: Settings > Collaborators > add teammates; then create a Project board and add these issues."
