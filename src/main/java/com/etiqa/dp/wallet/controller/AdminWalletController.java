package com.etiqa.dp.wallet.controller;

import com.etiqa.dp.common.exception.NotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * M5 eMoney Wallet (admin pages): PG-54, PG-55.
 * Phase 1: sample data kept in memory (reset on restart). No manual credit, no delete.
 */
@Controller
@RequestMapping("/admin/wallets")
public class AdminWalletController {

    public record Wallet(Long id, String customer, String email, BigDecimal balance, String status, String lastTxn) { }

    public record Row(String date, String description, String type, String reference,
                      String direction, BigDecimal amount, BigDecimal balanceAfter) { }

    private final List<Wallet> wallets = new ArrayList<>(List.of(
            new Wallet(1L, "Aisha Rahman", "aisha@etiqadp.test", new BigDecimal("1250.00"), "ACTIVE", "10 Dec 2026"),
            new Wallet(2L, "Daniel Tan", "daniel@etiqadp.test", new BigDecimal("300.00"), "ACTIVE", "8 Dec 2026"),
            new Wallet(3L, "Mei Ling Wong", "mei.ling@etiqadp.test", new BigDecimal("0.00"), "ACTIVE", "-"),
            new Wallet(4L, "Hafiz Ismail", "hafiz@etiqadp.test", new BigDecimal("75.50"), "SUSPENDED", "2 Dec 2026")));

    private final Map<Long, List<Row>> history = Map.of(
            1L, List.of(
                    new Row("10 Dec 2026", "Cashback payout", "Payout credit", "PAYOUT-1", "CREDIT",
                            new BigDecimal("200.00"), new BigDecimal("1250.00")),
                    new Row("3 Dec 2026", "Renewal of POL-1002", "Reinvestment", "RNW-1", "DEBIT",
                            new BigDecimal("480.00"), new BigDecimal("1050.00")),
                    new Row("20 Nov 2026", "Withdrawal to Maybank", "Withdrawal", "WDR-1", "DEBIT",
                            new BigDecimal("150.00"), new BigDecimal("1530.00")),
                    new Row("5 Nov 2026", "Surplus-sharing payout", "Payout credit", "PAYOUT-2", "CREDIT",
                            new BigDecimal("500.00"), new BigDecimal("1680.00"))),
            2L, List.of(
                    new Row("8 Dec 2026", "Withdrawal to Maybank", "Withdrawal", "WDR-6", "DEBIT",
                            new BigDecimal("60.00"), new BigDecimal("300.00")),
                    new Row("2 Dec 2026", "Withdrawal to RHB Bank", "Withdrawal", "WDR-5", "DEBIT",
                            new BigDecimal("120.00"), new BigDecimal("360.00"))),
            3L, List.of(),
            4L, List.of(
                    new Row("2 Dec 2026", "Donation", "Donation", "DON-1", "DEBIT",
                            new BigDecimal("10.00"), new BigDecimal("75.50"))));

    // ---- PG-54 wallet support ----
    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String status, Model model) {
        List<Wallet> rows = wallets.stream()
                .filter(w -> q == null || q.isBlank()
                        || w.customer().toLowerCase().contains(q.trim().toLowerCase())
                        || w.email().toLowerCase().contains(q.trim().toLowerCase()))
                .filter(w -> status == null || status.isBlank() || w.status().equals(status))
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        return "wallet/admin-list";
    }

    // ---- PG-55 wallet support details ----
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Wallet w = find(id);
        if (w == null) throw new NotFoundException("Wallet not found");
        model.addAttribute("w", w);
        model.addAttribute("rows", history.getOrDefault(id, List.of()));
        return "wallet/admin-detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam String status,
                               @RequestParam(required = false) String reason, RedirectAttributes ra) {
        Wallet w = find(id);
        if (w == null) throw new NotFoundException("Wallet not found");
        if (!"ACTIVE".equals(status) && !"SUSPENDED".equals(status)) {
            ra.addFlashAttribute("error", "Choose Active or Suspended.");
        } else if (reason == null || reason.isBlank()) {
            ra.addFlashAttribute("error", "Enter a reason for the status change.");
        } else {
            wallets.set(wallets.indexOf(w),
                    new Wallet(w.id(), w.customer(), w.email(), w.balance(), status, w.lastTxn()));
            ra.addFlashAttribute("success", "Wallet status changed. Sample data only: nothing is saved yet.");
        }
        return "redirect:/admin/wallets/" + id;
    }

    private Wallet find(Long id) {
        return wallets.stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
    }
}