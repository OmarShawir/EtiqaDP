package com.etiqa.dp.common.config;

import com.etiqa.dp.catalog.model.*;
import com.etiqa.dp.catalog.repository.PolicyHistoryRepository;
import com.etiqa.dp.catalog.repository.PolicyRepository;
import com.etiqa.dp.catalog.repository.ProductRepository;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.repository.UserRepository;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.model.TransactionType;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Demo data, NOT in the "test" profile. Each block runs only when its own table is empty,
 * so a module's seed can be added later without resetting the database.
 * Everyone adds their own module's sample data below (look for the TODO markers).
 *
 * Demo logins (development only, all use the same password):  Etiqa@2026
 *   admin@etiqadp.test      ADMIN
 *   officer1@etiqadp.test   OFFICER   (creates payouts)
 *   officer2@etiqadp.test   OFFICER   (approves payouts)
 *   aisha@etiqadp.test      CUSTOMER  (wallet RM 1,250.00; Personal Accident policy due soon)
 *   daniel@etiqadp.test     CUSTOMER  (wallet RM 300.00)
 *   mei.ling@etiqadp.test   CUSTOMER  (wallet RM 0.00)
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    static final String DEV_PASSWORD = "Etiqa@2026";

    private final UserRepository users;
    private final UserService userService;
    private final WalletService wallets;
    private final ProductRepository products;
    private final PolicyRepository policies;
    private final PolicyHistoryRepository policyHistory;

    public DataSeeder(UserRepository users, UserService userService, WalletService wallets,
                      ProductRepository products, PolicyRepository policies, PolicyHistoryRepository policyHistory) {
        this.users = users; this.userService = userService; this.wallets = wallets;
        this.products = products; this.policies = policies; this.policyHistory = policyHistory;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() == 0) seedUsers();
        if (products.count() == 0) seedCatalog();
        // TODO M8 (Hosam): 2 donation causes (only when the causes table is empty)
        // TODO M3/M4 (Omer): one PENDING_REVIEW payout created by officer1 for the approval demo
    }

    // ---------- M1 ----------

    private void seedUsers() {
        userService.create("Nur Aina Admin", "admin@etiqadp.test", "0123000001", DEV_PASSWORD, Role.ADMIN);
        userService.create("Farid Officer One", "officer1@etiqadp.test", "0123000002", DEV_PASSWORD, Role.OFFICER);
        userService.create("Siti Officer Two", "officer2@etiqadp.test", "0123000003", DEV_PASSWORD, Role.OFFICER);

        User aisha = customer("Aisha Rahman", "aisha@etiqadp.test", "0123000011");
        User daniel = customer("Daniel Tan", "daniel@etiqadp.test", "0123000012");
        customer("Mei Ling Chong", "mei.ling@etiqadp.test", "0123000013");

        wallets.credit(aisha.getId(), new BigDecimal("1250.00"), TransactionType.OPENING_BALANCE,
                "SEED-AISHA-1", "Opening demo balance");
        wallets.credit(daniel.getId(), new BigDecimal("300.00"), TransactionType.OPENING_BALANCE,
                "SEED-DANIEL-1", "Opening demo balance");
    }

    private User customer(String name, String email, String phone) {
        User u = userService.create(name, email, phone, DEV_PASSWORD, Role.CUSTOMER);
        wallets.createWallet(u.getId());
        return u;
    }

    // ---------- M2 ----------

    /** Dates are relative to today, so "due soon" and "expired" stay true whenever the demo runs. */
    private void seedCatalog() {
        Product pa = product("Personal Accident Basic", ProductType.INSURANCE, "100.00",
                "Cash benefit for accidental injury, disability or death, 24 hours a day, worldwide.");
        Product medical = product("Medical Card Plus", ProductType.INSURANCE, "1450.00",
                "Hospital room and board, surgery and outpatient cancer treatment with cashless admission.");
        Product motor = product("Motor Comprehensive", ProductType.INSURANCE, "850.00",
                "Covers your car against accident, fire and theft, plus third-party injury and property damage.");
        Product family = product("Family Takaful Protect", ProductType.TAKAFUL, "960.00",
                "Shariah-compliant family protection with a lump sum for your loved ones and a surplus share.");
        Product life = product("Life Secure Plan", ProductType.INSURANCE, "1200.00",
                "Life cover with a guaranteed cash value that grows every year you stay covered.");
        Product travel = product("Travel Takaful Lite", ProductType.TAKAFUL, "60.00",
                "Trip cancellation, lost baggage and overseas medical cover for short holidays.");
        travel.setActive(false);   // shows the "inactive products are hidden from customers" rule

        LocalDate today = LocalDate.now();
        User aisha = users.findByEmailIgnoreCase("aisha@etiqadp.test").orElse(null);
        User daniel = users.findByEmailIgnoreCase("daniel@etiqadp.test").orElse(null);
        User meiLing = users.findByEmailIgnoreCase("mei.ling@etiqadp.test").orElse(null);

        if (aisha != null) {
            // Due in 17 days: the renewal demo (README step 3, scenario A9).
            Policy p = policy("POL-2026-00001", aisha, pa, today.plusDays(17).minusYears(2), today.plusDays(17));
            history(p, PolicyEvent.PURCHASED, today.plusDays(17).minusYears(2), "SEED-POL-1");
            history(p, PolicyEvent.RENEWED, today.plusDays(17).minusYears(1), "SEED-POL-1-R1");
            Policy m = policy("POL-2026-00002", aisha, medical, today.minusMonths(6), today.plusMonths(6));
            history(m, PolicyEvent.PURCHASED, today.minusMonths(6), "SEED-POL-2");
        }
        if (daniel != null) {
            Policy p = policy("POL-2026-00003", daniel, motor, today.minusMonths(9), today.plusMonths(3));
            history(p, PolicyEvent.PURCHASED, today.minusMonths(9), "SEED-POL-3");
            Policy old = policy("POL-2026-00004", daniel, travel, today.minusMonths(14), today.minusMonths(2));
            old.setStatus(PolicyStatus.EXPIRED);
            history(old, PolicyEvent.PURCHASED, today.minusMonths(14), "SEED-POL-4");
        }
        if (meiLing != null) {
            Policy p = policy("POL-2026-00005", meiLing, family, today.minusMonths(10), today.plusMonths(2));
            history(p, PolicyEvent.PURCHASED, today.minusMonths(10), "SEED-POL-5");
        }
    }

    private Product product(String name, ProductType type, String premium, String description) {
        Product p = new Product();
        p.setName(name); p.setType(type); p.setPremium(new BigDecimal(premium));
        p.setDescription(description); p.setTermMonths(12);
        return products.save(p);
    }

    private Policy policy(String number, User customer, Product product, LocalDate start, LocalDate renewal) {
        return policies.save(new Policy(number, customer, product, start, renewal, product.getPremium()));
    }

    private void history(Policy policy, PolicyEvent event, LocalDate date, String reference) {
        policyHistory.save(new PolicyHistory(policy, event, policy.getPremium(), date.atTime(10, 0), reference));
    }
}
