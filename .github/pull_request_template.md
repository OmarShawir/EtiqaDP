<!-- PR title = Conventional Commit, e.g. feat(payout): add payout creation form -->

## What
<!-- One or two sentences. -->

## Why
<!-- Link the issue: Closes #12 -->

## Pages / modules touched
<!-- e.g. PG-31 Create payout (M3) -->

## How to test
1. Log in as ...
2. Go to ...
3. Expected result ...

## Phase
<!-- Tick one. Phase 1 (until 13 Dec 2026) is front-end only. -->
- [ ] Phase 1: pages with sample data
- [ ] Phase 2: real behaviour

## Checklist: every PR
- [ ] `./mvnw clean test` (or `.\mvnw.cmd clean test`) passes locally
- [ ] Uses the shared layout and fragments only (no new colours or fonts)
- [ ] One primary button per view
- [ ] Money uses `fragments/money`, status uses `fragments/badge`
- [ ] Empty, error and success states are done
- [ ] Financial and destructive actions use the confirm modal
- [ ] Keyboard and label checks (DESIGN.md A9)
- [ ] Matches the spec of its PG-xx in DESIGN.md Part B
- [ ] No unrelated changes, no secrets, no `target/` or IDE files
- [ ] Commit messages follow Conventional Commits

## Checklist: Phase 2 only (skip in Phase 1)
- [ ] Valid input works; invalid input shows a clear validation message
- [ ] Role and ownership checks are on the server (not only hidden buttons)
- [ ] Business rules are in the service layer, not the controller
- [ ] Money moves only through `WalletService`

## Screenshots
<!-- Before / after for any page change -->
