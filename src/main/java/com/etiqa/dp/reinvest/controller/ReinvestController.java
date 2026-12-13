package com.etiqa.dp.reinvest.controller;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * M7 Reinvestment and Renewal: PG-70, PG-71, PG-72.
 * Phase 1: sample data kept in memory (reset on restart). No money moves.
 */
@Controller
@RequestMapping("/customer/reinvest")
public class ReinvestController {

    /** A policy that can be renewed, or a product that can be bought. */
    public record Item(Long id, String name, BigDecimal premium) { }

    public record Request(Long id, String item, Long policyId, Long productId,
                          BigDecimal amount, String status, LocalDate date) {
        public String reference() { return "RNW-" + id; }
        public String dateText() {
            return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH));
        }
    }

    private final List<Item> policies = List.of(
            new Item(1L, "POL-1001 Family Takaful Plan", new BigDecimal("100.00")),
            new Item(2L, "POL-1002 Motor Comprehensive", new BigDecimal("480.00")));

    private final List<Item> products = List.of(
            new Item(1L, "Medical Card Basic", new BigDecimal("120.00")),
            new Item(2L, "Personal Accident Takaful", new BigDecimal("60.00")),
            new Item(3L, "Premier Life Protection", new BigDecimal("1800.00")));

    private final List<Request> requests = new ArrayList<>(List.of(
            new Request(1L, "POL-1002 Motor Comprehensive", 2L, null,
                    new BigDecimal("480.00"), "COMPLETED", LocalDate.of(2026, 11, 3)),
            new Request(2L, "Personal Accident Takaful", null, 2L,
                    new BigDecimal("60.00"), "CANCELLED", LocalDate.of(2026, 11, 20)),
            new Request(3L, "POL-1001 Family Takaful Plan", 1L, null,
                    new BigDecimal("100.00"), "PENDING", LocalDate.of(2026, 12, 10))));

    private final CurrentUser currentUser;
    private final WalletService wallets;

    public ReinvestController(CurrentUser currentUser, WalletService wallets) {
        this.currentUser = currentUser;
        this.wallets = wallets;
    }

    // ---- PG-72 history ----
    @GetMapping
    public String history(@RequestParam(required = false) String status,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                          Model model) {
        List<Request> rows = requests.stream()
                .filter(r -> status == null || status.isBlank() || r.status().equals(status))
                .filter(r -> from == null || !r.date().isBefore(from))
                .filter(r -> to == null || !r.date().isAfter(to))
                .sorted(Comparator.comparing(Request::id).reversed())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        model.addAttribute("status", status);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "reinvest/history";
    }

    // ---- PG-70 renew or buy ----
    @GetMapping("/new")
    public String newForm(@ModelAttribute("form") ReinvestForm form, Model model) {
        // Links from other pages: ?policyId=1 (PG-23) or ?productId=2 (PG-21)
        if (form.getProductId() != null && form.getPolicyId() == null) form.setChoice("BUY");
        return showForm(model);
    }

    @PostMapping("/new")
    public String submit(@ModelAttribute("form") ReinvestForm form, BindingResult result, Model model) {
        boolean renew = "RENEW".equals(form.getChoice());
        String field = renew ? "policyId" : "productId";
        Long selected = renew ? form.getPolicyId() : form.getProductId();
        Item item = (renew ? policies : products).stream()
                .filter(i -> i.id().equals(selected)).findFirst().orElse(null);

        if (item == null) {
            result.rejectValue(field, "required", renew ? "Choose a policy to renew." : "Choose a product to buy.");
        } else {
            BigDecimal shortBy = item.premium().subtract(balance());
            if (shortBy.signum() > 0) {
                result.rejectValue(field, "funds", "Your balance is RM " + shortBy.toPlainString() + " short.");
            }
        }
        if (result.hasErrors()) return showForm(model);

        Long id = form.getEditId();
        if (id == null || !"PENDING".equals(find(id).status())) {
            id = requests.stream().mapToLong(Request::id).max().orElse(0) + 1;
        } else {
            requests.remove(find(id));
        }
        requests.add(new Request(id, item.name(), renew ? item.id() : null, renew ? null : item.id(),
                item.premium(), "PENDING", LocalDate.now()));
        return "redirect:/customer/reinvest/" + id;
    }

    // ---- PG-71 review ----
    @GetMapping("/{id}")
    public String review(@PathVariable Long id, Model model) {
        Request request = find(id);
        BigDecimal balance = balance();
        model.addAttribute("r", request);
        model.addAttribute("balance", balance);
        model.addAttribute("remaining", balance.subtract(request.amount()));
        model.addAttribute("confirmTitle", "Pay RM " + request.amount().toPlainString() + "?");
        return "reinvest/review";
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, RedirectAttributes ra) {
        Request request = find(id);
        if (!"PENDING".equals(request.status())) {
            ra.addFlashAttribute("error", "This request can no longer be confirmed.");
        } else if (balance().compareTo(request.amount()) < 0) {
            ra.addFlashAttribute("error", "Your balance is not enough. Your wallet is unchanged.");
        } else {
            changeStatus(request, "COMPLETED");
            ra.addFlashAttribute("success", "Request completed. Sample data only: your wallet is not changed yet.");
        }
        return "redirect:/customer/reinvest/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        Request request = find(id);
        if ("PENDING".equals(request.status())) {
            changeStatus(request, "CANCELLED");
            ra.addFlashAttribute("success", "Request cancelled. No money was moved.");
        } else {
            ra.addFlashAttribute("error", "Only a pending request can be cancelled.");
        }
        return "redirect:/customer/reinvest";
    }

    private String showForm(Model model) {
        model.addAttribute("policies", policies);
        model.addAttribute("products", products);
        model.addAttribute("balance", balance());
        return "reinvest/new";
    }

    private BigDecimal balance() {
        return wallets.getBalance(currentUser.id());
    }

    private Request find(Long id) {
        return requests.stream().filter(r -> r.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Request not found"));
    }

    private void changeStatus(Request r, String status) {
        requests.set(requests.indexOf(r), new Request(r.id(), r.item(), r.policyId(), r.productId(),
                r.amount(), status, r.date()));
    }
}
