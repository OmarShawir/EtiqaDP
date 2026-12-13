package com.etiqa.dp.donation.controller;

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
import java.util.Comparator;
import java.util.List;

/** M8 customer pages: PG-82 to PG-85. Phase 1: sample data, no money moves. */
@Controller
@RequestMapping("/customer")
public class DonationController {

    private final DonationSampleData data;
    private final CurrentUser currentUser;
    private final WalletService wallets;

    public DonationController(DonationSampleData data, CurrentUser currentUser, WalletService wallets) {
        this.data = data;
        this.currentUser = currentUser;
        this.wallets = wallets;
    }

    // ---- PG-82 ----
    @GetMapping("/donate")
    public String causes(Model model) {
        model.addAttribute("balance", wallets.getBalance(currentUser.id()));
        model.addAttribute("causes", data.causes().stream().filter(DonationSampleData.Cause::active).toList());
        return "donation/donate";
    }

    // ---- PG-83 ----
    @GetMapping("/donate/{causeId}")
    public String form(@PathVariable Long causeId, Model model) {
        model.addAttribute("form", new DonationForm());
        return showForm(activeCause(causeId), model);
    }

    @PostMapping("/donate/{causeId}")
    public String donate(@PathVariable Long causeId, @ModelAttribute("form") DonationForm form,
                         BindingResult result, Model model, RedirectAttributes ra) {
        DonationSampleData.Cause cause = activeCause(causeId);
        BigDecimal amount = parse(form.getAmount());
        if (amount == null) {
            result.rejectValue("amount", "format", "Enter an amount with at most 2 decimals, for example 20.00.");
        } else if (amount.compareTo(BigDecimal.ONE) < 0) {
            result.rejectValue("amount", "minimum", "The minimum donation is RM 1.00.");
        } else if (amount.compareTo(wallets.getBalance(currentUser.id())) > 0) {
            result.rejectValue("amount", "funds", "Amount is higher than your balance. Enter a smaller amount.");
        }
        if (result.hasErrors()) return showForm(cause, model);

        DonationSampleData.Donation donation = data.addDonation(currentUser.get().getName(), cause, amount);
        ra.addFlashAttribute("success", "Thank you. Sample data only: your wallet is not changed yet.");
        return "redirect:/customer/donations/" + donation.id();
    }

    // ---- PG-84 ----
    @GetMapping("/donations/{id}")
    public String receipt(@PathVariable Long id, Model model) {
        DonationSampleData.Donation donation = data.donation(id);
        if (!donation.donor().equals(currentUser.get().getName())) {
            throw new NotFoundException("Donation not found");
        }
        model.addAttribute("d", donation);
        return "donation/receipt";
    }

    // ---- PG-85 ----
    @GetMapping("/donations")
    public String history(@RequestParam(required = false) Long causeId,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                          Model model) {
        String me = currentUser.get().getName();
        List<DonationSampleData.Donation> rows = data.donations().stream()
                .filter(d -> d.donor().equals(me))
                .filter(d -> causeId == null || d.causeId().equals(causeId))
                .filter(d -> from == null || !d.date().isBefore(from))
                .filter(d -> to == null || !d.date().isAfter(to))
                .sorted(Comparator.comparing(DonationSampleData.Donation::id).reversed())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("total", data.total(rows));
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        model.addAttribute("causes", data.causes());
        model.addAttribute("causeId", causeId);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "donation/history";
    }

    private DonationSampleData.Cause activeCause(Long id) {
        DonationSampleData.Cause cause = data.cause(id);
        if (!cause.active()) throw new NotFoundException("Cause not found");
        return cause;
    }

    private String showForm(DonationSampleData.Cause cause, Model model) {
        model.addAttribute("cause", cause);
        model.addAttribute("balance", wallets.getBalance(currentUser.id()));
        return "donation/form";
    }

    private static BigDecimal parse(String text) {
        if (text == null || !text.trim().matches("\\d{1,7}(\\.\\d{1,2})?")) return null;
        return new BigDecimal(text.trim()).setScale(2);
    }
}
