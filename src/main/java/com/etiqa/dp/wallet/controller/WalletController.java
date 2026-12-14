package com.etiqa.dp.wallet.controller;

import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * M5 eMoney Wallet (customer pages): PG-50 to PG-53.
 * Phase 1: sample data kept in the controller. No money moves.
 */
@Controller
@RequestMapping("/customer/wallet")
public class WalletController {

    public record Txn(Long id, LocalDateTime at, String description, String type, String reference,
                      String direction, BigDecimal amount, BigDecimal balanceAfter) {
        public LocalDate date() { return at.toLocalDate(); }
        public String dateText() { return at.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)); }
        public String dateTimeText() { return at.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH)); }
        public BigDecimal signed() { return "CREDIT".equals(direction) ? amount : amount.negate(); }
        public String sourceUrl() {
            return switch (type) {
                case "Payout credit" -> "/customer/payouts";
                case "Withdrawal" -> "/customer/withdrawals";
                case "Reinvestment" -> "/customer/reinvest";
                case "Donation" -> "/customer/donations";
                default -> "/customer/wallet";
            };
        }
        public String sourceLabel() {
            return switch (type) {
                case "Payout credit" -> "View payouts";
                case "Withdrawal" -> "View withdrawals";
                case "Reinvestment" -> "View reinvestments";
                case "Donation" -> "View donations";
                default -> "View wallet";
            };
        }
    }

    // Newest first. Balances are consistent: 1180 +500 -150 -480 +200 = 1250.
    private final List<Txn> transactions = List.of(
            new Txn(4L, LocalDateTime.of(2026, 12, 10, 9, 30), "Cashback payout", "Payout credit", "PAYOUT-1",
                    "CREDIT", new BigDecimal("200.00"), new BigDecimal("1250.00")),
            new Txn(3L, LocalDateTime.of(2026, 12, 3, 14, 5), "Renewal of POL-1002", "Reinvestment", "RNW-1",
                    "DEBIT", new BigDecimal("480.00"), new BigDecimal("1050.00")),
            new Txn(2L, LocalDateTime.of(2026, 11, 20, 11, 15), "Withdrawal to Maybank", "Withdrawal", "WDR-1",
                    "DEBIT", new BigDecimal("150.00"), new BigDecimal("1530.00")),
            new Txn(1L, LocalDateTime.of(2026, 11, 5, 16, 40), "Surplus-sharing payout", "Payout credit", "PAYOUT-2",
                    "CREDIT", new BigDecimal("500.00"), new BigDecimal("1680.00")));

    private final CurrentUser currentUser;
    private final WalletService wallets;

    public WalletController(CurrentUser currentUser, WalletService wallets) {
        this.currentUser = currentUser;
        this.wallets = wallets;
    }

    // ---- PG-50 wallet dashboard ----
    // Demo helpers: add ?empty=true or ?suspended=true to the URL to show those states.
    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "false") boolean empty,
                            @RequestParam(defaultValue = "false") boolean suspended,
                            Model model) {
        model.addAttribute("balance", wallets.getBalance(currentUser.id()));
        model.addAttribute("walletStatus", suspended ? "SUSPENDED" : "ACTIVE");
        model.addAttribute("recent", empty ? List.<Txn>of() : transactions);
        return "wallet/dashboard";
    }

    // ---- PG-51 transactions ----
    @GetMapping("/transactions")
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(required = false) String direction,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        List<Txn> rows = transactions.stream()
                .filter(t -> type == null || type.isBlank() || t.type().equals(type))
                .filter(t -> direction == null || direction.isBlank() || t.direction().equals(direction))
                .filter(t -> from == null || !t.date().isBefore(from))
                .filter(t -> to == null || !t.date().isAfter(to))
                .sorted(Comparator.comparing(Txn::at).reversed())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        model.addAttribute("type", type);
        model.addAttribute("direction", direction);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "wallet/transactions";
    }

    // ---- PG-52 transaction details ----
    @GetMapping("/transactions/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Txn t = transactions.stream().filter(x -> x.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Transaction not found"));
        model.addAttribute("t", t);
        return "wallet/transaction-detail";
    }

    // ---- PG-53 statement ----
    @GetMapping("/statement")
    public String statement(@RequestParam(defaultValue = "THIS_MONTH") String period,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                            Model model) {
        LocalDate today = LocalDate.now();
        LocalDate start;
        LocalDate end;
        if ("LAST_MONTH".equals(period)) {
            start = today.minusMonths(1).withDayOfMonth(1);
            end = start.withDayOfMonth(start.lengthOfMonth());
        } else if ("CUSTOM".equals(period)) {
            start = from != null ? from : today.withDayOfMonth(1);
            end = to != null ? to : today;
        } else {
            start = today.withDayOfMonth(1);
            end = today.withDayOfMonth(today.lengthOfMonth());
        }
        final LocalDate s = start;
        final LocalDate e = end;
        List<Txn> rows = transactions.stream()
                .filter(t -> !t.date().isBefore(s) && !t.date().isAfter(e))
                .sorted(Comparator.comparing(Txn::at))
                .toList();
        BigDecimal credits = rows.stream().filter(t -> "CREDIT".equals(t.direction()))
                .map(Txn::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal debits = rows.stream().filter(t -> "DEBIT".equals(t.direction()))
                .map(Txn::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal opening;
        BigDecimal closing;
        if (rows.isEmpty()) {
            closing = balanceAt(e);
            opening = closing;
        } else {
            Txn first = rows.get(0);
            opening = first.balanceAfter().subtract(first.signed());
            closing = rows.get(rows.size() - 1).balanceAfter();
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
        model.addAttribute("rows", rows);
        model.addAttribute("period", period);
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("periodText", start.format(fmt) + " to " + end.format(fmt));
        model.addAttribute("opening", opening);
        model.addAttribute("credits", credits);
        model.addAttribute("debits", debits);
        model.addAttribute("closing", closing);
        return "wallet/statement";
    }

    private BigDecimal balanceAt(LocalDate end) {
        return transactions.stream().filter(t -> !t.date().isAfter(end))
                .max(Comparator.comparing(Txn::at)).map(Txn::balanceAfter)
                .orElse(new BigDecimal("1180.00"));
    }
}