# EtiqaDP — Design System and Page Specifications

SCSE 3203 Special Topics | Semester 1 2026/2027 | Group 6

This single file replaces per-page Figma designs. It has two parts:

- **Part A — Design System:** colours, type, spacing, components and patterns. Everyone follows it.
- **Part B — Page Specifications:** every page (PG-xx from `pages.md`) described in detail: layout, elements, states, validation and data.

Implementation target: **Thymeleaf + Bootstrap 5**. The design system is applied by overriding Bootstrap CSS variables in one file, `static/css/etiqa.css`. Nobody writes page-specific colours or fonts.

> Rule of thumb: if a page needs something that is not in Part A, add it to Part A first (small PR), then use it.

---

# PART A — DESIGN SYSTEM

## A1. Principles

1. **Money is serious.** Calm, clear, no decoration near amounts. Numbers are the biggest thing on any money screen.
2. **Etiqa identity.** Yellow is the accent, near-black is the ink. Yellow is never used as text colour on white (fails contrast).
3. **One main action per screen.** One primary (yellow) button per view. Everything else is secondary or a link.
4. **Never silent.** Every action ends with a visible result: flash message, status badge change, or redirect with confirmation.
5. **Simulation is disclosed.** Any screen that moves money shows the line: *"Simulated payment. No real money moves."*
6. **Same thing, same look.** One status badge, one money format, one table style, one form style.

## A2. Colour

Official Etiqa mark colours: yellow `#FFB81D`, ink `#231F20`. The UI palette below is tuned for screens and accessibility.

### Brand and neutral tokens

| Token | CSS variable | Hex | Use |
|---|---|---|---|
| Yellow | `--ed-yellow` | `#FFC20E` | Primary button fill, active nav indicator, highlights |
| Yellow soft | `--ed-yellow-soft` | `#FFF1BD` | Selected row, info highlight, focus ring fill |
| Yellow deep | `--ed-yellow-deep` | `#E5A800` | Primary button hover/active |
| Ink | `--ed-ink` | `#1D1D1B` | Headings, body text, navbar background, dark sections |
| Ink 80 | `--ed-ink-80` | `#3A3A38` | Hover on ink surfaces |
| Muted text | `--ed-muted` | `#585C63` | Secondary text, helper text, table headers |
| Border | `--ed-border` | `#E1E3E7` | Cards, tables, inputs |
| Border strong | `--ed-border-strong` | `#8A9099` | Input border (rest state) |
| Surface | `--ed-surface` | `#FFFFFF` | Cards, modals |
| Surface muted | `--ed-surface-muted` | `#F3F4F6` | Page background, table header, empty states |

### Status tokens (text on soft background)

Never rely on colour alone: every status also has a text label (and an icon where listed).

| Meaning | Text | Soft background | Used by |
|---|---|---|---|
| Success / credit | `#18794A` | `#DCF3E5` | Approved, Completed, Active, Credit, Matched |
| Warning / waiting | `#8A5A00` | `#FFF1BD` | Pending review, Pending, Processing, Due soon |
| Danger / debit | `#B3261E` | `#FBE3E1` | Rejected, Failed, Suspended, Mismatch, Debit |
| Neutral | `#585C63` | `#F3F4F6` | Draft, Cancelled, Inactive |
| Info | `#1F4E8C` | `#E3EDFA` | Missing credit (needs attention), Resolved |

**Do not use** red/maroon as a brand colour. Red appears only as `danger` meaning (errors, failed, debit).

### Contrast rules

- Body text ink on white: 16:1. Muted on white: 6.7:1. Both pass AA.
- **Ink text on yellow buttons.** Never white on yellow.
- Focus ring: 3 px `--ed-ink` outline offset 2 px on every focusable element (visible on both white and yellow).

## A3. Typography

| Role | Font | Fallback |
|---|---|---|
| Display / headings / numbers | **Bricolage Grotesque** | `system-ui, sans-serif` |
| Body / UI | **Mulish** | `system-ui, sans-serif` |

Load both from Google Fonts with `display=swap`. Numbers in tables use `font-variant-numeric: tabular-nums` so columns align.

| Style | Font / weight | Size / line | Use |
|---|---|---|---|
| Display | Bricolage 800 | 68/72 (desktop), 40/44 (mobile) | Landing hero only |
| H1 | Bricolage 700 | 36/42 | Page title (one per page) |
| H2 | Bricolage 700 | 28/34 | Section title |
| H3 | Bricolage 600 | 22/28 | Card title |
| H4 | Bricolage 600 | 18/24 | Sub-section, modal title |
| Number XL | Bricolage 800 | 48/52 | Wallet balance |
| Number M | Bricolage 700 | 32/38 | Stat cards |
| Body L | Mulish 400 | 18/28 | Intro paragraphs |
| Body | Mulish 400 | 16/26 | Default |
| Body strong | Mulish 700 | 16/26 | Labels, emphasis |
| Small | Mulish 400 | 14/22 | Helper text, table cells |
| Caption | Mulish 600 | 12/18 | Badges, table headers (uppercase, +0.04em) |
| Button | Mulish 700 | 16/24 | All buttons |

Rules: maximum line length 70 characters for paragraphs. Do not use more than two weights on one screen area. Sentence case everywhere (no ALL CAPS except table headers and badges).

## A4. Spacing, layout, shape

- **Spacing scale (px):** 4, 8, 12, 16, 24, 32, 48, 64. Use only these. (Bootstrap `1`=4, `2`=8, `3`=16, `4`=24, `5`=48.)
- **Container:** max width 1200 px, centred. Gutter 24 px desktop, 16 px mobile.
- **Grid:** Bootstrap 12 columns. Breakpoints: ≥1200 desktop, 768–1199 tablet, <768 mobile.
- **Radius:** inputs and buttons 10 px, cards 16 px, badges and chips 999 px (pill), modals 20 px.
- **Elevation:** cards are glass surfaces with a 1 px white border and the soft glass shadow (see Part D). Dropdowns and modals use `0 8px 24px rgba(29,29,27,.12)`.
- **Icons:** Bootstrap Icons, 20 px, stroke weight default, colour = text colour. Icon-only buttons need `aria-label`.
- **Page background:** the shared glass background (soft Etiqa-yellow glow on warm white, see Part D). Content sits on glass cards. `--ed-surface-muted` is the solid fallback.

## A5. Bootstrap override (starting `etiqa.css`)

This is the base layer. The glass layer in Part D sits on top of it in the same file and wins where they differ (background, card surface, shadow).

```css
:root {
  --ed-yellow:#FFC20E; --ed-yellow-soft:#FFF1BD; --ed-yellow-deep:#E5A800;
  --ed-ink:#1D1D1B; --ed-muted:#585C63; --ed-border:#E1E3E7;
  --ed-border-strong:#8A9099; --ed-surface-muted:#F3F4F6;

  --bs-body-font-family:'Mulish',system-ui,sans-serif;
  --bs-body-color:var(--ed-ink);
  --bs-body-bg:var(--ed-surface-muted);
  --bs-border-color:var(--ed-border);
  --bs-border-radius:10px; --bs-border-radius-lg:16px;
  --bs-link-color:var(--ed-ink); --bs-link-hover-color:var(--ed-ink);
  --bs-primary:var(--ed-yellow); --bs-primary-rgb:255,194,14;
  --bs-success:#18794A; --bs-warning:#8A5A00; --bs-danger:#B3261E; --bs-info:#1F4E8C;
}
h1,h2,h3,h4,.display-number{font-family:'Bricolage Grotesque',system-ui,sans-serif;}
a{text-decoration:underline;text-underline-offset:3px;}
:focus-visible{outline:3px solid var(--ed-ink);outline-offset:2px;}
.btn-primary{--bs-btn-bg:var(--ed-yellow);--bs-btn-border-color:var(--ed-yellow);
  --bs-btn-color:var(--ed-ink);--bs-btn-hover-bg:var(--ed-yellow-deep);
  --bs-btn-hover-border-color:var(--ed-yellow-deep);--bs-btn-hover-color:var(--ed-ink);
  --bs-btn-active-bg:var(--ed-yellow-deep);--bs-btn-active-color:var(--ed-ink);font-weight:700;}
.btn-dark{--bs-btn-bg:var(--ed-ink);--bs-btn-border-color:var(--ed-ink);}
.card{border:1px solid var(--ed-border);border-radius:16px;box-shadow:none;}
.money{font-variant-numeric:tabular-nums;font-weight:700;}
.money-credit{color:#18794A;} .money-debit{color:#B3261E;}
```

## A6. Components

Each component is a Thymeleaf fragment in `templates/fragments/` (name in brackets). Use them; do not re-style.

### Buttons

| Type | Look | When |
|---|---|---|
| Primary | Yellow fill, ink text, 700 | The one main action (Submit, Confirm, Save) |
| Secondary | White fill, 1 px ink border, ink text | Cancel, Back, other actions |
| Dark | Ink fill, white text | Actions on yellow/neutral surfaces, Approve |
| Danger | White fill, red border and text; filled red in the confirm modal | Reject, Cancel payout, Remove, Deactivate |
| Link | Ink text, underlined | Inline navigation |

Sizes: default height 44 px (touch target), small 36 px (table rows only). States: hover darker, focus ring, disabled 40% opacity with `not-allowed` cursor, loading shows spinner and disables (prevents double submit on money actions).

### Money display `[fragments/money :: amount(value)]`

- Format `RM 1,234.50`: "RM" + non-breaking space, thousands separator, always 2 decimals.
- Right-aligned in tables. Credit shows `+RM 100.00` green, debit shows `−RM 100.00` red (use a real minus sign, not a hyphen).
- Balance in Number XL on wallet screens.

### Status badge `[fragments/badge :: status(type, value)]`

Pill, Caption style, soft background + coloured text + leading dot.

| Domain | Values → colour |
|---|---|
| Payout | DRAFT neutral · PENDING_REVIEW warning · APPROVED success · REJECTED danger · CANCELLED neutral |
| Withdrawal | PENDING warning · PROCESSING warning · COMPLETED success · FAILED danger (the refund is a wallet transaction, not a status) |
| Reinvestment | PENDING warning · COMPLETED success · CANCELLED neutral |
| Wallet / user / product / cause | ACTIVE success · SUSPENDED danger · INACTIVE neutral |
| Reconciliation | MATCHED success · MISSING_CREDIT info · AMOUNT_MISMATCH danger · RESOLVED info |
| Policy | ACTIVE success · DUE_SOON warning (computed from the renewal date) · EXPIRED neutral |
| Transaction direction | CREDIT success · DEBIT danger |

### Navbar `[fragments/navbar :: nav(role)]`

Ink background, 64 px high, Etiqa wordmark at left (logo on a white pill for contrast, height 32 px), role menu in the middle, bell + user menu at right. Active item: yellow 3 px underline and white text. Role label chip (Customer / Officer / Admin) in the user menu. On mobile: hamburger, menu becomes a full-width drawer. Only links the role may open are shown.

### Notification bell

Bell icon with unread count badge (yellow circle, ink number, max "9+"). Click opens a dropdown of the 5 latest, with "View all" link to PG-87.

### Flash messages `[fragments/flash]`

Top of content, below the title. Success (green), error (red), warning (amber), info (blue). Icon + text + close button; success auto-dismisses after 6 s, error does not. `role="alert"` for errors, `role="status"` for others.

### Form field `[fragments/field :: input(...)]`

Label above (Body strong), optional help text under the label (Small, muted), input 44 px high, 1 px strong-border, 10 px radius. Required fields marked with "(required)" text, not just an asterisk. Error: red border, red icon, message under the field in red Small text, `aria-describedby` linked. Values are kept after a failed submit. Password fields have a show/hide toggle. Money inputs have a fixed "RM" prefix, accept digits and one decimal point, and show the 2-decimal value on blur.

### Table

White card, header row on `--ed-surface-muted` with Caption headers, 56 px row height, 1 px row separators, hover row `--ed-yellow-soft` only if the row is clickable. Money right-aligned, dates left. Whole row clickable when a detail page exists, plus an explicit "View" link for keyboard users. Mobile: tables become stacked cards (label/value pairs). Sortable headers show an arrow and `aria-sort`.

### Filter bar

Single row above the table: fields (search, selects, date range) + "Apply" (secondary) + "Reset" (link). Filters stay in the query string so a page can be bookmarked and Back works.

### Pagination `[fragments/pagination]`

Previous / numbers (max 7 shown) / Next, plus "Showing 21–40 of 132". Default page size 20.

### Empty state `[fragments/empty]`

Centred in the card: 48 px icon, H4 title, one sentence of explanation, and (when relevant) a primary button. Example: *"No payouts yet. Payouts created for you will appear here."*

### Confirm modal `[fragments/confirm]`

Used for every financial or destructive action. Title says the action ("Withdraw RM 200.00?"), body repeats the key facts (amount, account), buttons: Cancel (secondary, left) and the action (primary or danger, right). Focus starts on Cancel. Esc closes. The action button shows a spinner after click.

### Timeline `[fragments/timeline :: step(label, detail, state)]`

Vertical list of steps with a dot and a line. Done = filled success dot, current = yellow dot, future = hollow grey, failed = red dot with ×. Each step shows label, date/time, and actor if known. Used for payout, withdrawal and reinvestment status.

### Stat card

White card, Caption label on top, Number M value, optional small trend/hint line. Whole card is a link when it leads somewhere.

### Detail list

Two-column definition list (label muted at left, value at right) inside a card, used on every "details" page.

### Breadcrumb and page header

Every page: breadcrumb (Small, muted) → H1 → optional one-line description → right-aligned primary action. Detail pages show a "Back to list" link.

## A7. Layout templates

| Template | Structure | Used by |
|---|---|---|
| **Public** | Simple top bar (logo + Log in / Register), content, footer | PG-01, PG-02, PG-03, PG-07 |
| **App shell** | Navbar → page header → flash → content (max 1200) → footer | All logged-in pages |
| **List page** | Header (+ action) → filter bar → table card → pagination | Lists and histories |
| **Form page** | Header → one centred card (max 640) → actions row | Create / edit forms |
| **Detail page** | Header → two columns (main details 8 cols, side status/timeline/actions 4 cols) | Details pages |
| **Dashboard** | Header → row of stat cards → two content cards | Home pages |

Footer on every page: *"EtiqaDP — course project. All money, bank transfers and policies are simulated."*

## A8. Content and tone

- Plain English, sentence case, short. Buttons are verbs: "Submit payout", "Confirm withdrawal".
- Error messages say what happened and what to do: *"Amount is higher than your balance (RM 120.00). Enter a smaller amount."*
- Never show raw exceptions, ids from the database as the only label, or stack traces.
- Dates: `12 Dec 2026, 14:30` (Asia/Kuala_Lumpur). Reference numbers: monospace, copy button where useful.
- Sample data must look real (Malaysian names, plausible amounts), never "test", "asdf", "Lorem".

## A9. Accessibility checklist (every page)

- One `<h1>`; headings in order. Landmarks: `header`, `nav`, `main`, `footer`.
- Every input has a visible `<label>`. Errors announced (`role="alert"`).
- All actions work with keyboard; focus order follows visual order; focus ring visible.
- Colour is never the only signal (badges carry text).
- Touch targets ≥ 44 px. Text zoom to 200% does not break layout.
- Images have `alt`; decorative icons `aria-hidden="true"`.

## A10. Standard states every page must handle

| State | Requirement |
|---|---|
| Loading / submitting | Button shows spinner, is disabled, prevents double submit |
| Empty | Empty-state block (A6) |
| Validation error | Field errors + summary banner at top, values kept |
| Not allowed | 403 page |
| Not found | 404 page; for another user's record, also 404 (do not reveal it exists) |
| Server error | 500 page, no technical detail |
| Success | Redirect (Post/Redirect/Get) + success flash |

---

# PART B — PAGE SPECIFICATIONS

Legend: **Access** = who can open. **Template** = layout from A7. Sample data is for Phase 1 (prototype); Phase 2 uses real data.

## B0. Common and entry pages

### PG-01 Landing page `/`
- **Access / template:** Public / Public.
- **Purpose:** Explain what EtiqaDP is in one screen and send people to Log in or Register.
- **Layout (desktop):** top bar (Etiqa logo, Log in secondary, Register primary). Hero: two columns. Left: H-Display headline *"Your Etiqa payout, straight to your wallet."*, one Body-L sentence (a payout is approved by a second officer, then credited once to your eMoney wallet), buttons **Register** (primary) and **Log in** (secondary), and the line "Payments are simulated." Right: product picture of a payout ticket becoming a wallet balance (the real product UI, not stock photo).
- **Sections below:** (1) "How it works" four steps: Officer creates payout → Second officer approves → Wallet is credited → Withdraw, reinvest or donate. (2) "Your wallet" ledger preview with credit and debit rows. (3) Call to action band on ink with yellow Register button. (4) Footer.
- **Not on this page:** role explanations, invented statistics, testimonials.
- **Mobile:** single column; hero picture below the buttons; steps stacked.
- **States:** a logged-in user opening `/` is redirected to their home page.

### PG-02 Login `/login`
- **Access / template:** Public / Public, centred card (max 440).
- **Elements:** H1 "Log in", Email, Password (show/hide), primary **Log in** button, link "Create an account", flash area.
- **Validation:** both fields required; email format.
- **Errors:** wrong credentials → *"Email or password is incorrect."* (never say which). Deactivated account → *"This account is inactive. Contact an administrator."* Lockout after repeated failures is out of scope for this prototype.
- **Success:** redirect by role: Customer → PG-04, Officer → PG-05, Admin → PG-06.
- **Sample accounts for the demo** are listed in README, not on the page.

### PG-03 Register `/register`
- **Access / template:** Public / Public, centred card (max 520).
- **Elements:** H1 "Create your account", Full name, Email, Phone, Password (with live rule hint: at least 8 characters, one letter, one number), Confirm password, primary **Create account**, link "I already have an account".
- **Validation:** all required; email unique (*"This email is already registered."*); phone Malaysian format `+60…`/`01…`; passwords match.
- **Success:** account created as Customer, wallet created automatically (balance RM 0.00), redirect to Login with success flash.
- **Rule:** self-registration only creates Customers. Officers and Admins are created by an Admin (PG-15).

### PG-04 Customer home `/customer/home`
- **Access / template:** Customer / Dashboard.
- **Elements:** H1 "Hello, {first name}". Balance card (large, Number XL, "Available balance", link "View wallet"). Quick actions row of three buttons: **Withdraw** (PG-62), **Reinvest** (PG-70), **Donate** (PG-82). Card "Upcoming renewals" (up to 3 policies due within 30 days, with date and Renew button). Card "Recent notifications" (latest 5, link to PG-87). Card "Recent activity" (latest 5 wallet transactions).
- **Empty states:** no renewals ("No policy is due soon."), no notifications, no transactions.
- **Mobile:** cards stack; quick actions become a 3-up icon row.

### PG-05 Officer home `/officer/home`
- **Access / template:** Officer / Dashboard.
- **Elements:** Stat cards: **Pending reviews** (count, links to PG-40), **My drafts** (count, links to PG-30 filtered DRAFT), **Reconciliation exceptions** (count, links to PG-43). Primary button **New payout**. Card "Waiting for my review" (latest 5 from queue). Card "My recent payouts" (latest 5 with badge).
- **Empty states:** "Nothing is waiting for your review."

### PG-06 Admin home `/admin/home`
- **Access / template:** Admin / Dashboard.
- **Elements:** Stat cards: Users, Wallets, Withdrawals (pending count), Causes (active). Shortcut grid: Create staff, Manage products, Manage causes, Audit log, Mock bank console, Reconciliation (view). Card "Latest audit entries" (5 rows).

### PG-07 Error pages `/error` (403, 404, 500)
- **Access / template:** Any / Public.
- **Elements:** Big status number in Bricolage, H1 title, one sentence, primary **Back to home** (goes to the user's home by role, or `/` if logged out).
- **Copy:** 403 *"You don't have access to this page."* · 404 *"We couldn't find that page."* · 500 *"Something went wrong on our side. Try again in a moment."*
- **Rule:** no stack trace, no exception class names.

## B1. M1 User Management

### PG-10 My profile `/profile`
- **Access / template:** Any / Detail page.
- **Elements:** Detail list: Name, Email, Phone, Role (chip), Member since. Buttons: **Edit profile** (PG-11), **Change password** (PG-12), link **My activity** (PG-13).

### PG-11 Edit profile `/profile/edit`
- **Access / template:** Any / Form page.
- **Elements:** Name (required), Phone (required), Email shown read-only with help text "Email can't be changed." Buttons **Save changes** (primary), Cancel.
- **Success:** back to PG-10 with flash "Profile updated." Action is written to the audit log.

### PG-12 Change password `/profile/password`
- **Access / template:** Any / Form page.
- **Elements:** Current password, New password (rule hint), Confirm new password. Primary **Change password**.
- **Validation:** current password must be correct; new ≠ current; confirm matches.
- **Success:** flash "Password changed." Audit entry written.

### PG-13 My activity `/profile/activity`
- **Access / template:** Any / List page.
- **Elements:** Table: Date and time, Action (e.g. "Logged in", "Changed password", "Withdrawal requested"), Details. Pagination. No filters.
- **Empty:** "No activity yet."

### PG-14 Users `/admin/users`
- **Access / template:** Admin / List page.
- **Elements:** Header with primary **Create staff** (PG-15). Filter bar: search (name or email), Role (All/Customer/Officer/Admin), Status (All/Active/Inactive). Table: Name, Email, Role chip, Status badge, Created, View. Pagination.
- **Empty:** "No users match these filters." with Reset link.

### PG-15 Create staff `/admin/users/new`
- **Access / template:** Admin / Form page.
- **Elements:** Name, Email, Role (radio: Officer / Admin), Temporary password (generated, with Copy button, shown once). Primary **Create account**.
- **Validation:** email unique; role required.
- **Success:** flash "Account created. Share the temporary password securely." Audit entry written.

### PG-16 User details `/admin/users/{id}`
- **Access / template:** Admin / Detail page.
- **Main column:** Detail list (name, email, phone, role, status, created, last login). Card "Recent activity" (10 rows).
- **Side column:** **Change role** (select + Save), **Activate / Deactivate** (danger style, uses confirm modal).
- **Rules:** an Admin cannot deactivate or demote themselves (buttons disabled with explanation). Every change is audited.

### PG-17 Audit log `/admin/audit`
- **Access / template:** Admin / List page.
- **Elements:** Filter bar: User (search), Action (select), Date from–to. Table: Date and time, User, Action, Entity (e.g. "Payout #1042"), Details (IP optional). Pagination (50 per page). Read-only. No edit or delete anywhere.

## B2. M2 Policy and Product Catalog

### PG-20 Product catalog `/customer/products`
- **Access / template:** Customer / custom card grid.
- **Elements:** Header "Products". Grid of cards (3 columns desktop, 1 mobile): product name (H3), type chip (e.g. Life, Medical, Motor), two-line description, premium (`RM 120.00 / year`), button **View details**. Only ACTIVE products.
- **Empty:** "No products are available right now."

### PG-21 Product details `/customer/products/{id}`
- **Access / template:** Customer / Detail page.
- **Main:** name, type, full description, premium in Number M, term (e.g. 12 months). **Side:** primary **Buy / Renew** (goes to PG-70 with the product pre-selected), note "Paid from your wallet balance."
- **States:** if the customer already owns it, the button reads **Renew** and links to PG-23.

### PG-22 My policies `/customer/policies`
- **Access / template:** Customer / List page.
- **Elements:** Filter: Status. Table: Policy number, Product, Premium (money), Status badge, Renewal date, View. Rows due within 30 days show the DUE SOON badge.
- **Empty:** "You don't have a policy yet." with button **Browse products**.

### PG-23 Policy details `/customer/policies/{id}`
- **Access / template:** Customer (owner only; others get 404) / Detail page.
- **Main:** detail list (policy number, product, premium, start date, renewal date, status). Card "History": table of purchases and renewals (date, type, amount, reference).
- **Side:** primary **Renew** (to PG-70 with this policy), status badge, days until renewal.

### PG-24 Manage products `/admin/products`
- **Access / template:** Admin / List page.
- **Elements:** Header primary **Add product** (PG-25). Filter: Status, search. Table: Name, Type, Premium, Status badge, Edit.

### PG-25 Add product `/admin/products/new`
- **Access / template:** Admin / Form page.
- **Elements:** Name, Type (select: Insurance, Takaful), Description (textarea, 500 max with counter), Premium (RM input, > 0), Term in months. Primary **Save product**, Cancel.
- **Validation:** name unique, premium positive with 2 decimals.

### PG-26 Edit product `/admin/products/{id}/edit`
- **Access / template:** Admin / Form page.
- **Elements:** Same form, pre-filled. Side card: **Activate / Deactivate** with explanation "Inactive products are hidden from customers; existing policies are not affected."

## B3. M3 Payout Management

### PG-30 Payouts `/officer/payouts`
- **Access / template:** Officer / List page.
- **Elements:** Primary **New payout** (PG-31). Filter bar: Date range, Type, Status, search by customer. Table: Reference, Customer, Policy, Type, Amount (right), Status badge, Created by, Date, View. Pagination.
- **Rows:** own DRAFT rows show an **Edit** link (PG-32).
- **Empty:** "No payouts match." / first-time "You haven't created any payout yet."

### PG-31 Create payout `/officer/payouts/new`
- **Access / template:** Officer / Form page (max 720).
- **Elements:** Customer (searchable select), Policy (select, loaded after the customer is chosen, only that customer's policies), Payout type (select: Claim, Surrender, Surplus sharing, Cashback), Amount (RM), Remarks (textarea, optional, 300).
- **Buttons:** **Submit for approval** (primary), **Save draft** (secondary), Cancel.
- **Validation:** all fields except remarks required; amount > 0 and ≤ configured maximum; policy belongs to the customer.
- **Success:** Submit → status PENDING_REVIEW, flash "Sent for approval", go to PG-33. Draft → PG-32.
- **Note under form:** "A different officer must approve this payout."

### PG-32 Edit draft `/officer/payouts/{id}/edit`
- **Access / template:** Officer who created it / Form page.
- **Elements:** same as PG-31, pre-filled. Extra **Cancel draft** (danger, confirm modal). Drafts are cancelled, never deleted (BR-08).
- **Rule:** only DRAFT status and only the creator; otherwise 403.

### PG-33 Payout details `/officer/payouts/{id}`
- **Access / template:** Officer / Detail page.
- **Main:** detail list (reference, customer, policy, type, amount, remarks, created by, created at, decided by, decision date, rejection reason if any). **Side:** status badge, **timeline** (Draft → Pending review → Approved/Rejected → Wallet credited), **Cancel payout** (danger, confirm modal, only while DRAFT or PENDING_REVIEW, only the creator).

### PG-34 My payouts `/customer/payouts`
- **Access / template:** Customer / List page.
- **Elements:** Table: Reference, Type, Amount, Status badge, Date, View. Only the customer's own payouts, and only PENDING_REVIEW, APPROVED or REJECTED (drafts are never shown). Filter: Status, date range.
- **Empty:** "No payouts yet. When Etiqa pays you, it will appear here."

### PG-35 My payout details `/customer/payouts/{id}`
- **Access / template:** Customer (owner) / Detail page.
- **Elements:** Amount (Number M), type, status badge, decision date, reference, link "View in wallet" (to the matching transaction PG-52 when approved). Rejected shows the reason in a neutral callout.

## B4. M4 Approval and Reconciliation

### PG-40 Review queue `/officer/approvals`
- **Access / template:** Officer / List page.
- **Elements:** Table of PENDING_REVIEW payouts created by **other** officers: Reference, Customer, Type, Amount, Submitted by, Submitted at, **Review** button. Oldest first. Own payouts never appear.
- **Empty:** "Nothing is waiting for your review."

### PG-41 Decision `/officer/approvals/{id}`
- **Access / template:** Officer (not the creator) / Detail page.
- **Main:** full payout summary (same as PG-33 without cancel), customer's name and policy.
- **Side card "Your decision":** **Approve** (dark button, confirm modal showing amount and customer) and **Reject** (danger outline; opens modal with required Reason textarea, min 10 characters).
- **Rules:** creator opening this page gets 403 with message "You can't approve your own payout." Payout already decided shows read-only with who decided and when. Approve credits the wallet once (idempotent); the page shows a success flash with the wallet transaction reference.

### PG-42 Approval history `/officer/approvals/history`
- **Access / template:** Officer, Admin (view) / List page.
- **Elements:** Filter: Decision, Decided by, Date range. Table: Payout reference, Amount, Created by, Decided by, Decision badge, Date, Reason (truncated, full on hover/expand), View.

### PG-43 Reconciliation `/officer/reconciliation`
- **Access / template:** Officer (Admin view) / List page.
- **Elements:** Primary **Run check** (Officer only). Summary stat cards: Checked, Matched, Missing, Mismatch, with last run time. Filter: Result. Table: Payout reference, Payout amount, Wallet credit amount, Result badge, Details link (to PG-44 for Missing/Mismatch).
- **Meaning:** Matched = approved payout has exactly one credit of the same amount. Missing = approved but no credit. Mismatch = amounts differ or more than one credit.
- **Empty (never run):** "Run a check to compare approved payouts with wallet credits."

### PG-44 Exception details `/officer/reconciliation/{id}`
- **Access / template:** Officer / Detail page.
- **Main:** two cards side by side: "Payout" (amount, status, date, reference) and "Wallet credit" (amount, date, reference, or "No credit found"). Difference line in red/blue.
- **Side:** Notes (textarea + Save note, history of notes), **Recheck** (secondary). After recheck the badge updates.

## B5. M5 eMoney Wallet

### PG-50 Wallet dashboard `/customer/wallet`
- **Access / template:** Customer / Dashboard.
- **Elements:** Balance card (Number XL, wallet status badge, "Available balance"). Three buttons: **Withdraw**, **Reinvest**, **Donate**. Card "Recent transactions" (10 rows: date, description, amount with +/−, balance after) with link "View all" (PG-51) and "Statement" (PG-53).
- **States:** suspended wallet shows a red banner "Your wallet is suspended. You can view it but not move money." and disables the three action buttons.
- **Empty:** "No transactions yet."

### PG-51 Transactions `/customer/wallet/transactions`
- **Access / template:** Customer / List page.
- **Elements:** Filter: Date range, Type (Payout credit, Withdrawal, Reinvestment, Donation, Refund), Direction (All/Credit/Debit). Table: Date, Description, Type, Reference, Amount (+green / −red, right), Balance after (right), View. Pagination.

### PG-52 Transaction details `/customer/wallet/transactions/{id}`
- **Access / template:** Customer (owner) / Detail page.
- **Elements:** Amount (Number M with sign colour), direction badge, date and time, type, reference (monospace, Copy), description, balance after, link to the source record (payout, withdrawal, reinvestment or donation).

### PG-53 Statement `/customer/wallet/statement`
- **Access / template:** Customer / custom print-friendly.
- **Elements:** Period selector (This month, Last month, Custom range) + **Show**. Summary: Opening balance, Total credits, Total debits, Closing balance. Table of all rows in the period. **Print** button (browser print; print CSS hides navbar, filters and buttons, black on white, header with customer name and period).
- **Check on screen:** opening + credits − debits = closing.

### PG-54 Wallet support `/admin/wallets`
- **Access / template:** Admin / List page.
- **Elements:** Search (customer name/email), Status filter. Table: Customer, Balance, Status badge, Last transaction, View.

### PG-55 Wallet support details `/admin/wallets/{id}`
- **Access / template:** Admin / Detail page.
- **Main:** wallet summary and read-only transactions table (no edit, no delete, no manual credit). **Side:** **Change status** (Active / Suspended) with required reason, confirm modal, audited.

## B6. M6 Bank Withdrawal

### PG-60 Bank accounts `/customer/bank-accounts`
- **Access / template:** Customer / List page.
- **Elements:** Primary **Add account**. Cards or table: Bank name, Holder name, Account number masked (`•••• 4821`), Edit, Remove (danger, confirm modal).
- **Empty:** "No bank account saved. Add one to withdraw money."

### PG-61 Add / edit account `/customer/bank-accounts/new` and `/{id}/edit`
- **Access / template:** Customer / Form page.
- **Elements:** Bank (select of Malaysian banks), Account holder name, Account number (digits only, 8–16). Buttons **Save account**, Cancel.
- **Note:** "Demo: an account number ending in 0000 will fail when withdrawing." (only shown in demo mode, see architecture decision).

### PG-62 Withdraw `/customer/withdrawals/new`
- **Access / template:** Customer / Form page.
- **Elements:** Available balance (top, Number M), Bank account (select; link "Add account" if none), Amount (RM). Primary **Continue** → PG-63.
- **Validation:** amount > 0, ≤ balance, ≥ minimum (RM 1.00). Wallet must be Active.
- **Error example:** *"Amount is higher than your balance (RM 120.00)."*

### PG-63 Confirm withdrawal `/customer/withdrawals/confirm`
- **Access / template:** Customer / Form page.
- **Elements:** Summary card: Amount, Bank and masked account, Balance after, Fee (RM 0.00). Line "Simulated payment. No real money moves." Buttons **Confirm withdrawal** (primary, spinner, no double submit) and **Back** (secondary, keeps values).
- **Success:** debit applied, withdrawal created PENDING, redirect to PG-65.

### PG-64 Withdrawal history `/customer/withdrawals`
- **Access / template:** Customer / List page.
- **Elements:** Filter: Status, date range. Table: Reference, Bank (masked), Amount, Status badge, Date, View. Primary **New withdrawal**.

### PG-65 Withdrawal details `/customer/withdrawals/{id}`
- **Access / template:** Customer (owner) / Detail page.
- **Main:** detail list (reference, amount, bank, requested at, completed at). **Side:** **timeline** Pending → Processing → Completed or Failed. Failed shows red callout: *"The bank could not process this transfer. Your RM 200.00 has been returned to your wallet."* with link to the refund transaction. The page refreshes status every 5 seconds while PENDING or PROCESSING (or has a Refresh button).

### PG-66 Withdrawal report `/admin/withdrawals`
- **Access / template:** Admin / List page.
- **Elements:** Filter: Date range, Status, customer search. Stat cards: Total requested, Completed, Failed, Refunded (amounts). Table: Reference, Customer, Amount, Status badge, Requested, Completed. Totals row at the bottom of the filtered set.

### PG-67 Mock bank console `/admin/mock-bank`
- **Access / template:** Admin / List page.
- **Purpose:** demo helper that plays the bank.
- **Elements:** Banner "Demo tool — simulates the bank." Table of PENDING/PROCESSING requests: Reference, Customer, Amount, Account, Age, buttons **Process now** (dark) and **Force fail** (danger, confirm modal). Auto-processing rule is displayed (e.g. "Requests are completed automatically after 30 seconds unless the account ends with 0000.").

## B7. M7 Reinvestment and Renewal

### PG-70 Renew or buy `/customer/reinvest/new`
- **Access / template:** Customer / Form page.
- **Elements:** Balance shown at top. Choice (radio cards): **Renew my policy** (select from own policies due or active) or **Buy a product** (select active product). Amount preview card (premium, balance, remaining balance after). Primary **Review request** → PG-71.
- **Validation:** balance ≥ premium; otherwise inline message *"Your balance is RM 40.00 short."* and button disabled.

### PG-71 Review request `/customer/reinvest/{id}`
- **Access / template:** Customer / Detail page.
- **Main:** summary (item, premium, balance, remaining). **Side:** **Confirm** (primary, spinner), **Edit** (secondary, back to PG-70), **Cancel request** (danger link, confirm modal). Line "Simulated payment."
- **After confirm:** status COMPLETED, wallet debited once, policy renewed/created, notification sent; page shows success state with link to PG-23.

### PG-72 Reinvestment history `/customer/reinvest`
- **Access / template:** Customer / List page.
- **Elements:** Filter: Status, date range. Table: Reference, Item (policy/product), Amount, Status badge, Date, View. Primary **New reinvestment**.

## B8. M8 Donation and Notifications

### PG-80 Manage causes `/admin/causes`
- **Access / template:** Admin / List page.
- **Elements:** Primary **Add cause**. Filter: Status. Table: Name, Description (truncated), Status badge, Total donated, Edit.

### PG-81 Add / edit cause `/admin/causes/new` and `/{id}/edit`
- **Access / template:** Admin / Form page.
- **Elements:** Name (unique), Description (textarea 300), Status toggle (Active/Inactive). Buttons **Save cause**, Cancel.

### PG-82 Donate `/customer/donate`
- **Access / template:** Customer / card grid.
- **Elements:** Balance at top. Cards for active causes: name (H3), description, button **Donate**. Wallet must be Active.
- **Empty:** "No causes are open for donations right now."

### PG-83 Donation form `/customer/donate/{causeId}`
- **Access / template:** Customer / Form page.
- **Elements:** Cause summary, Balance, Amount (RM; quick-pick chips RM 10, 20, 50, 100), Confirm. Primary **Donate**, opens confirm modal ("Donate RM 50.00 to {cause}?"). Line "Simulated payment."
- **Validation:** amount > 0 and ≤ balance; minimum RM 1.00.

### PG-84 Donation receipt `/customer/donations/{id}`
- **Access / template:** Customer (owner) / Detail page, print-friendly.
- **Elements:** "Donation receipt" title, reference (monospace), date, cause, amount, donor name, line "This is a demo receipt. No real donation was made." Buttons **Print**, **Back to donations**.

### PG-85 Donation history `/customer/donations`
- **Access / template:** Customer / List page.
- **Elements:** Filter: date range, cause. Table: Date, Cause, Amount, Reference, View receipt. Total donated shown above the table.

### PG-86 Donation report `/admin/donations`
- **Access / template:** Admin / List page.
- **Elements:** Filter: Date range, Cause. Stat cards: Total donated, Number of donations, Top cause. Table by cause with count and total, then donation rows (date, donor, cause, amount). Totals row.

### PG-87 Notifications `/notifications`
- **Access / template:** Any / List page.
- **Elements:** Header with **Mark all as read**. Filter: All / Unread. List (not table): icon by type, title, one-line message, time ago, unread rows with yellow-soft background and a dot. Click opens the related page and marks read. Row action: Mark read / unread. Pagination.
- **Types** (`NotificationType`): PAYOUT_CREDITED, PAYOUT_REJECTED, WITHDRAWAL_COMPLETED, WITHDRAWAL_FAILED, REINVESTMENT_COMPLETED, DONATION_MADE, WALLET_STATUS_CHANGED, RENEWAL_REMINDER.
- **Empty:** "You're all caught up."

### PG-88 Notification log `/admin/notifications`
- **Access / template:** Admin / List page.
- **Elements:** Stat cards by type (count per type for the period). Filter: Type, Date range, recipient search. Table: Date, Recipient, Type, Message, Read? (Yes/No). Read-only.

---

# PART C — HOW TO USE THIS FILE

1. **Build once:** Omar creates `etiqa.css`, the base layout, and the fragments listed in A6. Nobody else styles components.
2. **Each owner** builds their pages from Part B using the matching template in A7. If something is unclear, ask in the group chat and Omar updates this file; the file is the single source of truth.
3. **Review checklist for every PR** (copy into the PR description):
   - [ ] Uses shared layout and fragments only
   - [ ] One primary button per view
   - [ ] Money via money fragment, status via badge fragment
   - [ ] Empty, error, and success states done
   - [ ] Financial and destructive actions use the confirm modal
   - [ ] Keyboard and label checks from A9
   - [ ] Matches the spec of its PG-xx in Part B
4. **Change process:** edit this file in a small PR titled `docs(design): …`; tell the team in the group chat.

*Logo files: use the official Etiqa SVG supplied by the team (`static/img/etiqa-logo.svg`). Do not redraw or recolour it.*

---

# PART D — IMPLEMENTATION STATUS

The starter (Team Leader) already provides, so nobody rebuilds them:
- `static/css/etiqa.css` (all tokens, buttons, badges, timeline, modal, flash styles)
- `templates/layout/base.html` and `templates/fragments/` (navbar, flash, money, badge, empty, pagination, field, confirm, timeline)
- Live component page: run the app and open `/styleguide`
- Pages: PG-01 landing, PG-02 login, PG-03 register, PG-07 error pages, placeholder homes (PG-04/05/06)
- `WalletService` (credit, debit, refund, getBalance, createWallet) with tests, `AuditService`, `NotificationService`
- Seed users and demo wallets (see `docs/demo-script.md`)

How to start a page: copy the structure of `templates/auth/register.html` (form) or `templates/dev/styleguide.html` (list/table), put it in `templates/<module>/`, add a controller in your module, and follow the spec in Part B.

## Glass style (visual language)

The app uses a **glass** look. It is the current visual style and overrides the background and elevation rules of Part A where they differ: one shared page background (soft Etiqa-yellow glow on warm white, fixed while scrolling) and frosted translucent surfaces over it (cards, tables, dropdowns, modals, public top bar, inputs). Rules:
- Surfaces are `rgba(255,255,255,.58)` with `backdrop-filter: blur(18px)`, a 1 px white border and a soft shadow (token `--ed-glass-*` in `etiqa.css`).
- Text on glass is always ink on a light surface (contrast stays above AA). Never put glass over another glass more than two levels deep.
- The logged-in navbar and the dark CTA band are dark glass (ink at ~88% opacity), so white text stays readable.
- Fallbacks are built in: browsers without `backdrop-filter`, and users with "reduce transparency", get solid white surfaces.
- Do not add per-page backgrounds; the shared background is what makes the glass read correctly.
