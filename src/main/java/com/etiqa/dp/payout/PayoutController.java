package com.etiqa.dp.payout;

import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.common.security.CurrentUser;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.etiqa.dp.payout.PayoutDemoData.Payout;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Controller
public class PayoutController {
    private final PayoutDemoData demo;
    private final CurrentUser currentUser;

    public PayoutController(PayoutDemoData demo, CurrentUser currentUser) {
        this.demo = demo;
        this.currentUser = currentUser;
    }

    @GetMapping("/officer/payouts")
    public String payouts(@RequestParam(required = false) String status,
                          @RequestParam(required = false) String type,
                          @RequestParam(required = false) String customer,
                          @RequestParam(defaultValue = "0") int page,
                          Model model) {
        var filtered = demo.all().stream()
                .filter(p -> status == null || status.isBlank() || status.equals("All statuses") || p.status().equals(status))
                .filter(p -> type == null || type.isBlank() || type.equals("All types") || p.type().equals(type))
                .filter(p -> customer == null || customer.isBlank() || p.customer().toLowerCase().contains(customer.toLowerCase()))
                .toList();
        var payoutPage = new PageImpl<>(filtered, PageRequest.of(Math.max(page, 0), 5), filtered.size());
        model.addAttribute("payouts", payoutPage.getContent());
        model.addAttribute("page", payoutPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", type);
        model.addAttribute("customerSearch", customer);
        return "payout/payouts";
    }

    @GetMapping("/officer/payouts/new")
    public String newPayout(@RequestParam(defaultValue = "false") boolean errors, Model model) {
        model.addAttribute("showErrors", errors);
        return "payout/payout-form";
    }

    @GetMapping("/officer/payouts/{id}/edit")
    public String editPayout(@PathVariable long id, Model model) {
        Payout payout = demo.byId(id);
        if (!payout.status().equals("DRAFT") || !payout.createdBy().equals(currentUser.get().getName())) {
            throw new org.springframework.security.access.AccessDeniedException("Only the creator can edit their own draft");
        }
        model.addAttribute("payout", payout);
        model.addAttribute("cancelAction", "/officer/payouts/" + id + "/cancel");
        model.addAttribute("showErrors", false);
        return "payout/payout-form";
    }

    @PostMapping("/officer/payouts/{id}/cancel")
    public String cancelDraft(@PathVariable long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: the payout was not changed.");
        return "redirect:/officer/payouts/" + id;
    }

    @GetMapping("/officer/payouts/{id}")
    public String payoutDetails(@PathVariable long id, Model model) {
        model.addAttribute("payout", demo.byId(id));
        model.addAttribute("cancelAction", "/officer/payouts/" + id + "/cancel");
        return "payout/payout-detail";
    }

    @GetMapping("/customer/payouts")
    public String customerPayouts(@RequestParam(required = false) String status,
                                 @RequestParam(required = false) String from,
                                 @RequestParam(required = false) String to,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model) {
        LocalDate fromDate = parseDate(from);
        LocalDate toDate = parseDate(to);
        var filtered = demo.all().stream()
                .filter(p -> p.customer().equals(currentUser.get().getName()))
                .filter(p -> !p.status().equals("DRAFT"))
                .filter(p -> status == null || status.isBlank() || p.status().equals(status))
                .filter(p -> fromDate == null || !payoutDate(p).isBefore(fromDate))
                .filter(p -> toDate == null || !payoutDate(p).isAfter(toDate))
                .toList();
        var payoutPage = new PageImpl<>(filtered, PageRequest.of(Math.max(page, 0), 2), filtered.size());
        model.addAttribute("payouts", payoutPage.getContent());
        model.addAttribute("page", payoutPage);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("fromDate", from);
        model.addAttribute("toDate", to);
        return "payout/customer-payouts";
    }

    @GetMapping("/customer/payouts/{id}")
    public String customerPayoutDetails(@PathVariable long id, Model model) {
        Payout payout = demo.byId(id);
        if (!payout.customer().equals(currentUser.get().getName())) {
            throw new NotFoundException("Payout not found");
        }
        model.addAttribute("payout", payout);
        return "payout/customer-payout-detail";
    }

    private LocalDate parseDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value);
    }

    private LocalDate payoutDate(Payout payout) {
        return LocalDateTime.parse(payout.createdAt(), DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH))
                .toLocalDate();
    }
}
