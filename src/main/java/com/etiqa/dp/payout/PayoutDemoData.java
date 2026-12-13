package com.etiqa.dp.payout;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class PayoutDemoData {
    public record Payout(long id, String reference, String customer, String policy, String type,
                         BigDecimal amount, String status, String createdBy, String createdAt,
                         String submittedAt, String decidedBy, String decidedAt, String reason,
                         String remarks) {}

    private final List<Payout> payouts = List.of(
            new Payout(1042, "PAYOUT-1042", "Aisha Rahman", "POL-2024-0182", "Cashback",
                    new BigDecimal("200.00"), "PENDING_REVIEW", "Farid Officer One",
                    "12 Dec 2026, 09:12", "12 Dec 2026, 09:18", "—", "—", "—",
                    "Annual surplus cashback"),
            new Payout(1043, "PAYOUT-1043", "Daniel Tan", "POL-2023-0067", "Claim",
                    new BigDecimal("850.00"), "APPROVED", "Siti Officer Two",
                    "11 Dec 2026, 14:02", "11 Dec 2026, 14:10", "Farid Officer One",
                    "12 Dec 2026, 08:45", "—", "Approved claim benefit"),
            new Payout(1044, "PAYOUT-1044", "Mei Ling Chong", "POL-2025-0321", "Surrender",
                    new BigDecimal("420.50"), "DRAFT", "Farid Officer One",
                    "12 Dec 2026, 10:25", "—", "—", "—", "—", "Pending document check"),
            new Payout(1045, "PAYOUT-1045", "Aisha Rahman", "POL-2024-0182", "Surplus sharing",
                    new BigDecimal("125.00"), "REJECTED", "Siti Officer Two",
                    "9 Dec 2026, 11:00", "9 Dec 2026, 11:10", "Farid Officer One",
                    "9 Dec 2026, 15:30", "Supporting document does not match the policy.", ""),
            new Payout(1038, "PAYOUT-1038", "Daniel Tan", "POL-2023-0067", "Claim",
                    new BigDecimal("320.00"), "APPROVED", "Farid Officer One",
                    "8 Dec 2026, 10:10", "8 Dec 2026, 10:12", "Siti Officer Two",
                    "8 Dec 2026, 11:00", "—", "Approved claim benefit"),
            new Payout(1034, "PAYOUT-1034", "Aisha Rahman", "POL-2024-0182", "Cashback",
                    new BigDecimal("500.00"), "APPROVED", "Siti Officer Two",
                    "7 Dec 2026, 09:10", "7 Dec 2026, 09:12", "Farid Officer One",
                    "7 Dec 2026, 10:00", "—", "Annual cashback"));

    public List<Payout> all() { return payouts; }
    public Payout byId(long id) {
        return payouts.stream().filter(p -> p.id() == id).findFirst()
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND));
    }
    public List<Payout> pending() { return payouts.stream().filter(p -> p.status().equals("PENDING_REVIEW")).toList(); }
    public List<Payout> decisions() { return payouts.stream().filter(p -> !p.status().equals("DRAFT")).toList(); }
}
