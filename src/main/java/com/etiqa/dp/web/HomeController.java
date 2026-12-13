package com.etiqa.dp.web;

import com.etiqa.dp.audit.AuditLog;
import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.catalog.service.CatalogService;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

/**
 * Role home pages (placeholders: PG-04 Hosam, PG-05 Omer, PG-06 Omar replace the templates)
 * plus error pages and the styleguide. Owners: move your page into your own module package.
 */
@Controller
public class HomeController {

    private final CurrentUser currentUser;
    private final WalletService wallets;
    private final UserService users;
    private final CatalogService catalog;
    private final AuditService audit;

    public HomeController(CurrentUser currentUser, WalletService wallets, UserService users,
                          CatalogService catalog, AuditService audit) {
        this.currentUser = currentUser; this.wallets = wallets; this.users = users;
        this.catalog = catalog; this.audit = audit;
    }

    @GetMapping("/customer/home")
    public String customerHome(Model model) {
        model.addAttribute("balance", wallets.getBalance(currentUser.id()));
        // Phase 1 sample data (PG-04)
        model.addAttribute("renewals", List.of(new Renewal(1L, "POL-1001 Family Takaful Plan", "28 Dec 2026")));
        model.addAttribute("notices", List.of("Policy POL-1001 is due on 28 Dec 2026.",
                "RM 200.00 cashback was added to your wallet."));
        model.addAttribute("activity", List.of(
                new Activity("Cashback payout", "9 Dec 2026", new java.math.BigDecimal("200.00"), "CREDIT"),
                new Activity("Donation", "5 Dec 2026", new java.math.BigDecimal("10.00"), "DEBIT")));
        return "home/customer";
    }

    public record Renewal(Long policyId, String policy, String due) { }

    public record Activity(String description, String date, java.math.BigDecimal amount, String direction) { }

    @GetMapping("/officer/home")
    public String officerHome() { return "home/officer"; }

    /** PG-06 Admin home (Omar). Withdrawals and causes stat cards are added by M6 and M8 when those modules exist. */
    @GetMapping("/admin/home")
    public String adminHome(Model model) {
        var byRole = users.countByRole();
        model.addAttribute("activeUsers", users.activeUserCount());
        model.addAttribute("customers", byRole.get(Role.CUSTOMER));
        model.addAttribute("staff", byRole.get(Role.OFFICER) + byRole.get(Role.ADMIN));
        model.addAttribute("activeProducts", catalog.activeProductCount());
        model.addAttribute("activePolicies", catalog.activePolicyCount());
        List<AuditLog> latest = audit.latest();
        model.addAttribute("latestAudit", latest);
        model.addAttribute("names", users.namesByIds(latest.stream().map(AuditLog::getActorId)
                .filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toSet())));
        return "home/admin";
    }

    // ---- errors (PG-07) ----
    @GetMapping("/error/403")
    public String forbidden(jakarta.servlet.http.HttpServletResponse response) {
        response.setStatus(403);
        return "error/403";
    }

    // ---- living style guide: shows every shared component with sample data ----
    @GetMapping("/styleguide")
    public String styleguide(Model model) {
        model.addAttribute("page", new PageImpl<>(java.util.Collections.nCopies(20, "row"), PageRequest.of(1, 20), 132));
        model.addAttribute("badges", List.of("DRAFT", "PENDING_REVIEW", "APPROVED", "REJECTED", "CANCELLED",
                "PENDING", "PROCESSING", "COMPLETED", "FAILED", "ACTIVE", "SUSPENDED", "INACTIVE",
                "DUE_SOON", "EXPIRED", "MATCHED", "MISSING_CREDIT", "AMOUNT_MISMATCH", "RESOLVED", "CREDIT", "DEBIT"));
        return "dev/styleguide";
    }
}
