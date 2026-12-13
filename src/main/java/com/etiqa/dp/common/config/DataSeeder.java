package com.etiqa.dp.common.config;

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

/**
 * Demo data. Runs only when the users table is empty and NOT in the "test" profile.
 * Everyone adds their own module's sample data below (look for the TODO markers).
 *
 * Demo logins (development only, all use the same password):  Etiqa@2026
 *   admin@etiqadp.test      ADMIN
 *   officer1@etiqadp.test   OFFICER   (creates payouts)
 *   officer2@etiqadp.test   OFFICER   (approves payouts)
 *   aisha@etiqadp.test      CUSTOMER  (wallet RM 1,250.00)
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

    public DataSeeder(UserRepository users, UserService userService, WalletService wallets) {
        this.users = users; this.userService = userService; this.wallets = wallets;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0) return;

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

        // TODO M2 (Omar): products and policies for each customer
        // TODO M8 (Hosam): 2 donation causes
        // TODO M3/M4 (Omer): one PENDING_REVIEW payout created by officer1 for the approval demo
    }

    private User customer(String name, String email, String phone) {
        User u = userService.create(name, email, phone, DEV_PASSWORD, Role.CUSTOMER);
        wallets.createWallet(u.getId());
        return u;
    }
}
