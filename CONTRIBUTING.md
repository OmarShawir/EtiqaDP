# Contributing to EtiqaDP

This is the team workflow for Group 6. The goal is simple: **`main` always builds and runs, history is readable, and nobody overwrites anyone else's work.**

## 1. The rules in one minute

1. Never push directly to `main`. All work goes through a **branch + Pull Request**.
2. One branch = one small, focused task (one GitHub issue).
3. Commits follow **Conventional Commits** (section 4).
4. Pull the latest `main` before you start, and again before you open a PR.
5. Do not commit code that does not build.
6. Never commit secrets, `target/`, IDE folders or personal config.
7. The Team Leader reviews and merges. Nobody merges their own PR: the Team Leader's own PRs are reviewed by another member.

---

## 2. Branch workflow

```
main  ----o-----------o-----------o----   (always stable)
           \         / \         /
            feature/m3-payout-form
```

### Branch naming

`<type>/<module>-<short-description>` in lowercase with hyphens.

| Type | Use for | Example |
|---|---|---|
| `feature/` | New functionality | `feature/m3-payout-form` |
| `fix/` | Bug fix | `fix/m5-duplicate-credit` |
| `refactor/` | Code change without behaviour change | `refactor/m6-extract-bank-service` |
| `docs/` | Documentation only | `docs/readme-setup` |
| `chore/` | Build, config, dependencies | `chore/add-validation-dependency` |

Module codes: `m1` ... `m8`, or `common` for shared code.

### Daily flow

Git commands are the same in PowerShell, Git Bash and on Linux/macOS. Only the Maven Wrapper differs: **`.\mvnw.cmd`** in PowerShell, **`./mvnw`** in Git Bash, Linux and macOS.

```bash
# 1. Start from the latest main
git switch main
git pull

# 2. Create your branch
git switch -c feature/m3-payout-form

# 3. Work, then commit small and often (see section 4)
git add <files>
git commit -m "feat(payout): add payout creation form"

# 4. Before pushing, bring in the latest main
git fetch origin
git merge origin/main        # resolve conflicts here, not in the PR

# 5. Push and open a Pull Request
git push -u origin feature/m3-payout-form
```

After your PR is merged: switch back to `main`, pull, and delete the old branch.

```bash
git switch main
git pull
git branch -d feature/m3-payout-form
```

### Rules for branches

- Keep branches short-lived: **merge within 1-2 days**. Long branches cause painful conflicts.
- Stay inside **your own module's package** as much as possible. This is the best protection against conflicts.
- If you need to change a **shared file** (see section 7), tell the group first and keep that change in its own small PR.

---

## 3. Before you commit

```bash
git status      # what changed? is there anything you did not mean to include?
git diff        # read your own changes
./mvnw clean test   # does it still build?  (PowerShell: .\mvnw.cmd clean test)
```

Never use `git add .` blindly. Check `git status` first, or add specific files.

**Never commit:** `target/`, `.idea/`, `.vscode/`, `*.iml`, passwords, tokens, `.env`, local property overrides, or build output.

---

## 4. Commit messages

We use **Conventional Commits**:

```
<type>(<scope>): <short summary>

<optional body: what and why>

<optional footer: Closes #12>
```

### Types

| Type | Meaning |
|---|---|
| `feat` | New feature |
| `fix` | Bug fix |
| `refactor` | Restructure code, same behaviour |
| `style` | Formatting only (no logic change) |
| `docs` | Documentation |
| `test` | Add or change tests |
| `chore` | Build, config, dependencies |

### Scope

The module or area: `user`, `catalog`, `payout`, `approval`, `wallet`, `withdrawal`, `reinvest`, `donation`, `notification`, `audit`, `security`, `layout`, `design`, `db`, `build`, `ci`.

### Summary rules

- **Imperative mood**: "add", "fix", "remove" (not "added", "fixing").
- **Maximum 72 characters**, no full stop at the end.
- Say **what** changed, specifically.
- Body (optional): explain **why**, not a line-by-line list of the diff.
- Link the issue in the footer: `Closes #12`.

### Good and bad examples

| Bad | Good |
|---|---|
| `update` | `feat(payout): add payout creation form` |
| `fix bug` | `fix(wallet): reject duplicate transaction reference` |
| `done m3` | `feat(approval): block self-approval of payouts` |
| `changes` | `refactor(withdrawal): extract mock bank service` |
| `wip` / `asdf` | *(do not commit unfinished or meaningless work)* |

Example with body:

```
fix(withdrawal): refund failed withdrawal only once

A failed withdrawal could be refunded twice when the mock bank
callback was retried. Check for an existing refund reference before
crediting the wallet.

Closes #27
```

### One logical change per commit

- Do not mix unrelated work (for example a bug fix and a new page) in one commit.
- Do not make a single giant commit at the end of the day.
- If you made several changes, split them: `git add -p` lets you stage parts of a file.

### Fixing your own mistakes (only before pushing)

```bash
git commit --amend -m "better message"    # fix the last commit message
git restore --staged <file>               # unstage a file
```

Do **not** rewrite history that is already pushed to a shared branch.

---

## 5. Pull Requests

### Title

Same format as a commit message, because the PR title becomes the commit on `main`:

```
feat(payout): add payout creation form
```

### Description template

GitHub fills the description automatically from [`.github/pull_request_template.md`](.github/pull_request_template.md). Fill in every section and tick the checklist; do not delete items, write "n/a" instead.

### PR rules

- **Small PRs** (ideally under ~400 changed lines). Big PRs are hard to review and likely to conflict.
- Open the PR early if you want feedback; mark it as **Draft** while unfinished.
- The Team Leader reviews within the same day. Address comments with new commits.
- Merge method: **Squash and merge**, so `main` has one clean commit per PR.
- Delete the branch after merging.

### Reviewer checklist

- Does it build and run?
- Does it stay in the right module and follow the layers (Controller -> Service -> Repository)?
- Does any money change go through `WalletService`?
- Is validation and authorization present?
- Is the UI consistent with the shared layout?

---

## 6. Code conventions

### Layers

| Layer | Responsibility | Must not |
|---|---|---|
| Controller | Handle requests, bind forms, choose the view | Contain business rules or database code |
| Service | Business rules, validation logic, transactions | Depend on HTML or request objects |
| Repository | Database access | Contain business rules |
| Model | Entities | Contain request or view logic |

### Naming

- Packages: lowercase, per module (`com.etiqa.dp.payout.service`).
- Classes: `PascalCase` (`PayoutService`, `PayoutController`).
- Methods and variables: `camelCase`. Constants: `UPPER_SNAKE_CASE`.
- Templates: lowercase with hyphens, grouped by module (`templates/payout/payout-form.html`).
- URLs: lowercase and nouns, grouped by module (`/payouts`, `/payouts/{id}`, `/wallet/statement`).

### Money and security

- Use `BigDecimal` for money, never `double` or `float`.
- **All balance changes go through `WalletService`.** Do not update balances anywhere else.
- Validate input with Bean Validation annotations and show clear messages.
- Check **role and ownership** on the server side. Hiding a button is not security.
- Do not delete posted financial records. Use cancel or deactivate.

### Keep it clean

- No commented-out code, no stray `System.out.println`, no unused imports.
- Short methods with clear names. Add a comment only when the *why* is not obvious.

---

## 7. Shared files (change with care)

Changing these affects everyone. Announce in the group chat and keep the change in a small separate PR.

| File / area | Owner |
|---|---|
| `pom.xml` and dependencies | Team Leader |
| Base layout, navbar, shared CSS | Team Leader |
| Security configuration, `User`, `Role` | Team Leader (M1) |
| `WalletService` interface and wallet entities | Najmeldeen (M5), co-reviewed by the Team Leader |
| Notification service interface | Hosam (M8) |
| `application.properties` | Team Leader |

---

## 8. Database rules

- Everyone uses the same local database name `etiqadp` and the same development user (see README).
- Do not rename or remove a shared table or column without announcing it.
- Demo data lives in the shared seed data, not in personal local changes.
- If your local database gets into a bad state, drop and recreate it; never commit database dumps.

---

## 9. Handling conflicts

1. `git fetch origin` then `git merge origin/main` into your branch.
2. Open the conflicted files, keep the correct combination of both changes, and remove the markers (`<<<<<<<`, `=======`, `>>>>>>>`).
3. Run the app and make sure it still works.
4. `git add <files>` and `git commit` (the default merge message is fine).
5. If you are unsure whose change is right, ask the other author. Do not delete their work.

---

## 10. Definition of Done

The bar depends on the phase. **Phase 1 (until 13 Dec 2026) is front-end only.**

**Phase 1: a page is Done when:**

- [ ] It exists in `templates/<module>/` and matches its PG-xx spec in [DESIGN.md](docs/DESIGN.md) Part B.
- [ ] It uses the shared layout, navbar and fragments (money, badge, confirm modal).
- [ ] It opens from the navigation for the right role.
- [ ] It shows realistic sample data (hard-coded in the controller is fine), plus its empty state.
- [ ] It builds with `.\mvnw.cmd clean test` (Windows) or `./mvnw clean test`.
- [ ] The PR is reviewed and merged, and the issue is moved to **Done** on the board.

Entities, services, real saving, validation logic and new tests are **not** needed in Phase 1.

**Phase 2: a task is Done when:**

- [ ] It works locally with a valid case and an invalid-input case.
- [ ] Validation messages are clear.
- [ ] Role and ownership checks are in place on the server.
- [ ] It uses the shared layout and navigation.
- [ ] It builds with `.\mvnw.cmd clean test` (Windows) or `./mvnw clean test`.
- [ ] The PR is reviewed and merged.
- [ ] The issue is moved to **Done** on the board.

---

## 11. Team routine

- **Board:** GitHub Projects with To Do / In Progress / Done. Move your own cards. One card per task, assigned to one person.
- **Daily check-in** (short message in the group): what I did, what I'll do, what blocks me.
- **Integration check** during the demo weeks: run the full flow (payout -> approval -> wallet -> withdraw / renew / donate) together.
- **Before each demo:** freeze new features, test on a clean database with seed data, and rehearse your own modules.

---

## 12. Quick command cheat sheet

```bash
git switch main && git pull                 # start fresh
git switch -c feature/m3-payout-form        # new branch
git status                                  # what changed
git add <file>                              # stage specific files
git commit -m "feat(payout): add form"      # commit
git fetch origin && git merge origin/main   # sync with main
git push -u origin <branch>                 # first push
git log --oneline --graph --decorate        # view history
.\mvnw.cmd spring-boot:run                  # run the app (PowerShell; Git Bash: ./mvnw)
.\mvnw.cmd clean test                       # build and test (PowerShell; Git Bash: ./mvnw)
```

**Windows notes:** open the terminal in the folder that contains `pom.xml`. Run `git config --global core.autocrlf true` once. Do not commit files from `target/` or `.vscode/`; they are ignored, so `git status` should not show them.
