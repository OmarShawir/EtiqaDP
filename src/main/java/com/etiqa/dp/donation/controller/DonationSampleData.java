package com.etiqa.dp.donation.controller;

import com.etiqa.dp.common.exception.NotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Phase 1 sample causes and donations, kept in memory (reset on restart). Replaced by repositories in Phase 2. */
@Component
public class DonationSampleData {

    public record Cause(Long id, String name, String description, boolean active) {
        public String status() { return active ? "ACTIVE" : "INACTIVE"; }
    }

    public record Donation(Long id, String donor, Long causeId, String cause, BigDecimal amount, LocalDate date) {
        public String reference() { return "DON-" + id; }
        public String dateText() {
            return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH));
        }
    }

    private final List<Cause> causes = new ArrayList<>(List.of(
            new Cause(1L, "Flood Relief Fund", "Emergency food and shelter for families affected by monsoon floods.", true),
            new Cause(2L, "Children's Education Fund", "School supplies and fees for children from low-income families.", true),
            new Cause(3L, "Ramadan Food Baskets", "Food baskets for households in need.", false)));

    private final List<Donation> donations = new ArrayList<>(List.of(
            new Donation(1L, "Aisha Rahman", 1L, "Flood Relief Fund", new BigDecimal("50.00"), LocalDate.of(2026, 11, 8)),
            new Donation(2L, "Daniel Tan", 2L, "Children's Education Fund", new BigDecimal("20.00"), LocalDate.of(2026, 11, 25)),
            new Donation(3L, "Aisha Rahman", 2L, "Children's Education Fund", new BigDecimal("10.00"), LocalDate.of(2026, 12, 5))));

    public List<Cause> causes() { return List.copyOf(causes); }

    public List<Donation> donations() { return List.copyOf(donations); }

    public Cause cause(Long id) {
        return causes.stream().filter(c -> c.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Cause not found"));
    }

    public Donation donation(Long id) {
        return donations.stream().filter(d -> d.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Donation not found"));
    }

    public BigDecimal total(List<Donation> rows) {
        return rows.stream().map(Donation::amount).reduce(new BigDecimal("0.00"), BigDecimal::add);
    }

    public Donation addDonation(String donor, Cause cause, BigDecimal amount) {
        Donation d = new Donation((long) donations.size() + 1, donor, cause.id(), cause.name(), amount, LocalDate.now());
        donations.add(d);
        return d;
    }

    public void saveCause(Long id, String name, String description, boolean active) {
        if (id == null) {
            causes.add(new Cause((long) causes.size() + 1, name, description, active));
        } else {
            causes.set(causes.indexOf(cause(id)), new Cause(id, name, description, active));
        }
    }
}
