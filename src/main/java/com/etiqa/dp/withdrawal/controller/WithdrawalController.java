package com.etiqa.dp.withdrawal.controller;

import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * M6 Bank Withdrawal (customer pages): PG-60 to PG-65.
 * Phase 1: sample data kept in memory (reset on restart). No money moves.
 */
@Controller
public class WithdrawalController {

    public record BankAccount(Long id, String bank, String holder, String number) {
        public String masked() {
            String last = number.length() > 4 ? number.substring(number.length() - 4) : number;
            return "\u2022\u2022\u2022\u2022 " + last;
        }
    }

    public record Withdrawal(Long id, String bank, String masked, BigDecimal amount, String status,
                             LocalDateTime requestedAt, LocalDateTime completedAt) {
        public String reference() { return "WDR-" + id; }
        public LocalDate date() { return requestedAt.toLocalDate(); }
        public String dateText() { return requestedAt.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)); }
        public String requestedText() { return requestedAt.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH)); }
        public String completedText() {
            return completedAt == null ? "-" : completedAt.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH));
        }
        public boolean open() { return "PENDING".equals(status) || "PROCESSING".equals(status); }
    }

    public record Step(String label, String detail, String state) { }

    private static final List<String> BANKS = List.of("Maybank", "CIMB Bank", "Public Bank", "RHB Bank",
            "Hong Leong Bank", "AmBank", "Bank Islam", "Bank Rakyat");
    private static final BigDecimal MINIMUM = new BigDecimal("1.00");

    private final List<BankAccount> accounts = new ArrayList<>(List.of(
            new BankAccount(1L, "Maybank", "Aisha Rahman", "1234564821"),
            new BankAccount(2L, "CIMB Bank", "Aisha Rahman", "7601239005"),
            new BankAccount(3L, "Public Bank", "Aisha Rahman", "5566770000")));

    private final List<Withdrawal> withdrawals = new ArrayList<>(List.of(
            new Withdrawal(1L, "Maybank", "\u2022\u2022\u2022\u2022 4821", new BigDecimal("150.00"), "COMPLETED",
                    LocalDateTime.of(2026, 11, 20, 11, 15), LocalDateTime.of(2026, 11, 20, 11, 16)),
            new Withdrawal(2L, "Public Bank", "\u2022\u2022\u2022\u2022 0000", new BigDecimal("50.00"), "FAILED",
                    LocalDateTime.of(2026, 11, 28, 10, 0), LocalDateTime.of(2026, 11, 28, 10, 1)),
            new Withdrawal(3L, "CIMB Bank", "\u2022\u2022\u2022\u2022 9005", new BigDecimal("80.00"), "PROCESSING",
                    LocalDateTime.of(2026, 12, 13, 20, 10), null),
            new Withdrawal(4L, "Maybank", "\u2022\u2022\u2022\u2022 4821", new BigDecimal("30.00"), "PENDING",
                    LocalDateTime.of(2026, 12, 13, 22, 45), null)));

    private final CurrentUser currentUser;
    private final WalletService wallets;

    public WithdrawalController(CurrentUser currentUser, WalletService wallets) {
        this.currentUser = currentUser;
        this.wallets = wallets;
    }

    // ================= PG-60 bank accounts =================
    // Demo helper: add ?empty=true to show the empty state.
    @GetMapping("/customer/bank-accounts")
    public String accountList(@RequestParam(defaultValue = "false") boolean empty, Model model) {
        model.addAttribute("accounts", empty ? List.<BankAccount>of() : accounts);
        return "withdrawal/accounts";
    }

    // ================= PG-61 add / edit account =================
    @GetMapping("/customer/bank-accounts/new")
    public String newAccount(@ModelAttribute("form") BankAccountForm form, Model model) {
        return accountForm(model);
    }

    @GetMapping("/customer/bank-accounts/{id}/edit")
    public String editAccount(@PathVariable Long id, Model model) {
        BankAccount a = findAccount(id);
        if (a == null) throw new NotFoundException("Bank account not found");
        BankAccountForm form = new BankAccountForm();
        form.setEditId(a.id());
        form.setBank(a.bank());
        form.setHolderName(a.holder());
        form.setAccountNumber(a.number());
        model.addAttribute("form", form);
        return accountForm(model);
    }

    @PostMapping("/customer/bank-accounts/save")
    public String saveAccount(@ModelAttribute("form") BankAccountForm form, BindingResult result,
                              Model model, RedirectAttributes ra) {
        String number = form.getAccountNumber() == null ? "" : form.getAccountNumber().replace(" ", "");
        if (form.getBank() == null || form.getBank().isBlank()) {
            result.rejectValue("bank", "required", "Choose a bank.");
        }
        if (form.getHolderName() == null || form.getHolderName().isBlank()) {
            result.rejectValue("holderName", "required", "Enter the account holder name.");
        }
        if (!number.matches("\\d{8,16}")) {
            result.rejectValue("accountNumber", "format", "Account number must be 8 to 16 digits.");
        }
        if (result.hasErrors()) return accountForm(model);

        BankAccount old = form.getEditId() == null ? null : findAccount(form.getEditId());
        if (old != null) {
            accounts.set(accounts.indexOf(old),
                    new BankAccount(old.id(), form.getBank(), form.getHolderName().trim(), number));
        } else {
            long id = accounts.stream().mapToLong(BankAccount::id).max().orElse(0) + 1;
            accounts.add(new BankAccount(id, form.getBank(), form.getHolderName().trim(), number));
        }
        ra.addFlashAttribute("success", "Bank account saved.");
        return "redirect:/customer/bank-accounts";
    }

    @PostMapping("/customer/bank-accounts/{id}/remove")
    public String removeAccount(@PathVariable Long id, RedirectAttributes ra) {
        accounts.removeIf(a -> a.id().equals(id));
        ra.addFlashAttribute("success", "Bank account removed.");
        return "redirect:/customer/bank-accounts";
    }

    // ================= PG-62 withdraw =================
    @GetMapping("/customer/withdrawals/new")
    public String newWithdrawal(@ModelAttribute("form") WithdrawalForm form, Model model) {
        return withdrawForm(model);
    }

    @PostMapping("/customer/withdrawals/new")
    public String continueWithdrawal(@ModelAttribute("form") WithdrawalForm form, BindingResult result,
                                     Model model, RedirectAttributes ra) {
        if (form.getAccountId() == null || findAccount(form.getAccountId()) == null) {
            result.rejectValue("accountId", "required", "Choose a bank account.");
        }
        BigDecimal amount = parseAmount(form.getAmount());
        if (amount == null || amount.signum() <= 0) {
            result.rejectValue("amount", "invalid", "Enter an amount greater than zero.");
        } else if (amount.compareTo(MINIMUM) < 0) {
            result.rejectValue("amount", "min", "The minimum withdrawal is RM 1.00.");
        } else if (amount.compareTo(balance()) > 0) {
            result.rejectValue("amount", "funds",
                    "Amount is higher than your balance (RM " + balance().toPlainString() + ").");
        }
        if (result.hasErrors()) return withdrawForm(model);

        ra.addAttribute("accountId", form.getAccountId());
        ra.addAttribute("amount", amount.toPlainString());
        return "redirect:/customer/withdrawals/confirm";
    }

    // ================= PG-63 confirm =================
    @GetMapping("/customer/withdrawals/confirm")
    public String confirmPage(@RequestParam(required = false) Long accountId,
                              @RequestParam(required = false) String amount, Model model) {
        BankAccount account = accountId == null ? null : findAccount(accountId);
        BigDecimal value = parseAmount(amount);
        BigDecimal balance = balance();
        if (account == null || value == null || value.compareTo(MINIMUM) < 0 || value.compareTo(balance) > 0) {
            return "redirect:/customer/withdrawals/new";
        }
        model.addAttribute("account", account);
        model.addAttribute("amount", value);
        model.addAttribute("balance", balance);
        model.addAttribute("balanceAfter", balance.subtract(value));
        return "withdrawal/confirm";
    }

    @PostMapping("/customer/withdrawals/confirm")
    public String confirm(@RequestParam Long accountId, @RequestParam String amount, RedirectAttributes ra) {
        BankAccount account = findAccount(accountId);
        BigDecimal value = parseAmount(amount);
        if (account == null || value == null || value.compareTo(MINIMUM) < 0 || value.compareTo(balance()) > 0) {
            ra.addFlashAttribute("error", "This withdrawal could not be submitted. Please check the details.");
            return "redirect:/customer/withdrawals/new";
        }
        long id = withdrawals.stream().mapToLong(Withdrawal::id).max().orElse(0) + 1;
        withdrawals.add(new Withdrawal(id, account.bank(), account.masked(), value, "PENDING",
                LocalDateTime.now(), null));
        ra.addFlashAttribute("success", "Withdrawal requested. Sample data only: your wallet is not changed yet.");
        return "redirect:/customer/withdrawals/" + id;
    }

    // ================= PG-64 history =================
    @GetMapping("/customer/withdrawals")
    public String history(@RequestParam(required = false) String status,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                          Model model) {
        List<Withdrawal> rows = withdrawals.stream()
                .filter(w -> status == null || status.isBlank() || w.status().equals(status))
                .filter(w -> from == null || !w.date().isBefore(from))
                .filter(w -> to == null || !w.date().isAfter(to))
                .sorted(Comparator.comparing(Withdrawal::id).reversed())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "withdrawal/history";
    }

    // ================= PG-65 details =================
    @GetMapping("/customer/withdrawals/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Withdrawal w = withdrawals.stream().filter(x -> x.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Withdrawal not found"));
        model.addAttribute("w", w);
        model.addAttribute("steps", steps(w));
        return "withdrawal/detail";
    }

    // ---- helpers ----
    private String accountForm(Model model) {
        model.addAttribute("banks", BANKS);
        return "withdrawal/account-form";
    }

    private String withdrawForm(Model model) {
        model.addAttribute("accounts", accounts);
        model.addAttribute("balance", balance());
        return "withdrawal/new";
    }

    private BigDecimal balance() {
        return wallets.getBalance(currentUser.id());
    }

    private BankAccount findAccount(Long id) {
        return accounts.stream().filter(a -> a.id().equals(id)).findFirst().orElse(null);
    }

    private static BigDecimal parseAmount(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return new BigDecimal(text.trim().replace(",", "")).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<Step> steps(Withdrawal w) {
        String requested = w.requestedText();
        String finished = w.completedText();
        return switch (w.status()) {
            case "PENDING" -> List.of(new Step("Pending", requested, "current"),
                    new Step("Processing", null, ""), new Step("Completed", null, ""));
            case "PROCESSING" -> List.of(new Step("Pending", requested, "done"),
                    new Step("Processing", "The bank is processing the transfer", "current"),
                    new Step("Completed", null, ""));
            case "COMPLETED" -> List.of(new Step("Pending", requested, "done"),
                    new Step("Processing", null, "done"), new Step("Completed", finished, "done"));
            default -> List.of(new Step("Pending", requested, "done"),
                    new Step("Processing", null, "done"), new Step("Failed", finished, "failed"));
        };
    }
}