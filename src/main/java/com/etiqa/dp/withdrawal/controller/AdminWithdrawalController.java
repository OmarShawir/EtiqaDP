package com.etiqa.dp.withdrawal.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * M6 Bank Withdrawal (admin pages): PG-66 report and PG-67 mock bank console.
 * Phase 1: sample data kept in memory (reset on restart). No money moves.
 */
@Controller
public class AdminWithdrawalController {

    public record Req(Long id, String customer, String bank, String masked, BigDecimal amount,
                      String status, LocalDateTime requestedAt, LocalDateTime completedAt) {
        public String reference() { return "WDR-" + id; }
        public LocalDate date() { return requestedAt.toLocalDate(); }
        public String requestedText() {
            return requestedAt.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH));
        }
        public String completedText() {
            return completedAt == null ? "-" : completedAt.format(DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH));
        }
        public boolean open() { return "PENDING".equals(status) || "PROCESSING".equals(status); }
        public String ageText() {
            long m = Math.max(0, Duration.between(requestedAt, LocalDateTime.now()).toMinutes());
            if (m < 60) return m + " min";
            if (m < 1440) return (m / 60) + " h";
            return (m / 1440) + " d";
        }
    }

    private final List<Req> requests = new ArrayList<>(List.of(
            new Req(1L, "Aisha Rahman", "Maybank", "\u2022\u2022\u2022\u2022 4821", new BigDecimal("150.00"), "COMPLETED",
                    LocalDateTime.of(2026, 11, 20, 11, 15), LocalDateTime.of(2026, 11, 20, 11, 16)),
            new Req(2L, "Aisha Rahman", "Public Bank", "\u2022\u2022\u2022\u2022 0000", new BigDecimal("50.00"), "FAILED",
                    LocalDateTime.of(2026, 11, 28, 10, 0), LocalDateTime.of(2026, 11, 28, 10, 1)),
            new Req(3L, "Aisha Rahman", "CIMB Bank", "\u2022\u2022\u2022\u2022 9005", new BigDecimal("80.00"), "PROCESSING",
                    LocalDateTime.of(2026, 12, 13, 20, 10), null),
            new Req(4L, "Aisha Rahman", "Maybank", "\u2022\u2022\u2022\u2022 4821", new BigDecimal("30.00"), "PENDING",
                    LocalDateTime.of(2026, 12, 13, 22, 45), null),
            new Req(5L, "Daniel Tan", "RHB Bank", "\u2022\u2022\u2022\u2022 3310", new BigDecimal("120.00"), "COMPLETED",
                    LocalDateTime.of(2026, 12, 2, 9, 0), LocalDateTime.of(2026, 12, 2, 9, 2)),
            new Req(6L, "Daniel Tan", "Maybank", "\u2022\u2022\u2022\u2022 7788", new BigDecimal("60.00"), "COMPLETED",
                    LocalDateTime.of(2026, 12, 8, 15, 20), LocalDateTime.of(2026, 12, 8, 15, 21)),
            new Req(7L, "Mei Ling Wong", "Bank Islam", "\u2022\u2022\u2022\u2022 0000", new BigDecimal("40.00"), "FAILED",
                    LocalDateTime.of(2026, 12, 10, 13, 5), LocalDateTime.of(2026, 12, 10, 13, 6))));

    // ---- PG-66 withdrawal report ----
    @GetMapping("/admin/withdrawals")
    public String report(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String status,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         Model model) {
        List<Req> rows = requests.stream()
                .filter(r -> q == null || q.isBlank() || r.customer().toLowerCase().contains(q.trim().toLowerCase()))
                .filter(r -> status == null || status.isBlank() || r.status().equals(status))
                .filter(r -> from == null || !r.date().isBefore(from))
                .filter(r -> to == null || !r.date().isAfter(to))
                .sorted(Comparator.comparing(Req::id).reversed())
                .toList();
        BigDecimal failed = sum(rows, "FAILED");
        model.addAttribute("rows", rows);
        model.addAttribute("totalRequested", sum(rows, null));
        model.addAttribute("totalCompleted", sum(rows, "COMPLETED"));
        model.addAttribute("totalFailed", failed);
        model.addAttribute("totalRefunded", failed);
        model.addAttribute("q", q);
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "withdrawal/admin-report";
    }

    // ---- PG-67 mock bank console ----
    @GetMapping("/admin/mock-bank")
    public String console(Model model) {
        model.addAttribute("rows", requests.stream().filter(Req::open)
                .sorted(Comparator.comparing(Req::id)).toList());
        return "withdrawal/mock-bank";
    }

    @PostMapping("/admin/mock-bank/{id}/process")
    public String process(@PathVariable Long id, RedirectAttributes ra) {
        return settle(id, "COMPLETED", "Request completed. Sample data only: no wallet is changed yet.", ra);
    }

    @PostMapping("/admin/mock-bank/{id}/fail")
    public String fail(@PathVariable Long id, RedirectAttributes ra) {
        return settle(id, "FAILED", "Request failed. In Phase 2 the amount is refunded to the wallet once.", ra);
    }

    private String settle(Long id, String newStatus, String message, RedirectAttributes ra) {
        Req r = requests.stream().filter(x -> x.id().equals(id)).findFirst().orElse(null);
        if (r == null || !r.open()) {
            ra.addFlashAttribute("error", "This request is no longer waiting for the bank.");
        } else {
            requests.set(requests.indexOf(r), new Req(r.id(), r.customer(), r.bank(), r.masked(),
                    r.amount(), newStatus, r.requestedAt(), LocalDateTime.now()));
            ra.addFlashAttribute("success", message);
        }
        return "redirect:/admin/mock-bank";
    }

    private static BigDecimal sum(List<Req> rows, String status) {
        return rows.stream().filter(r -> status == null || r.status().equals(status))
                .map(Req::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}