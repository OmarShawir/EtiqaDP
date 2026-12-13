package com.etiqa.dp.approval;

import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.payout.PayoutDemoData;
import com.etiqa.dp.payout.PayoutDemoData.Payout;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Controller
public class ApprovalController {
    public record ReconciliationRow(long id, String reference, BigDecimal payoutAmount,
                                    BigDecimal creditAmount, String result) {}

    private final PayoutDemoData demo;
    private final CurrentUser currentUser;

    public ApprovalController(PayoutDemoData demo, CurrentUser currentUser) {
        this.demo = demo;
        this.currentUser = currentUser;
    }

    @GetMapping("/officer/approvals")
    public String queue(Model model) {
        model.addAttribute("payouts", demo.pending().stream()
                .filter(p -> !p.createdBy().equals(currentUser.get().getName())).toList());
        return "approval/queue";
    }

    @GetMapping("/officer/approvals/{id}")
    public String decision(@PathVariable long id, @RequestParam(defaultValue = "false") boolean errors, Model model) {
        Payout payout = demo.byId(id);
        model.addAttribute("payout", payout);
        model.addAttribute("ownPayout", payout.createdBy().equals(currentUser.get().getName()));
        model.addAttribute("showErrors", errors);
        model.addAttribute("approvalTitle", "Approve " + payout.reference() + "?");
        model.addAttribute("approvalMessage", String.format(Locale.US,
                "The completed workflow credits %s RM %,.2f once. This demo will not save or credit anything.",
                payout.customer(), payout.amount()));
        model.addAttribute("approvalAction", "/officer/approvals/" + id + "/approve");
        return "approval/decision";
    }

    @GetMapping("/officer/approvals/history")
    public String history(@RequestParam(required = false) String decision,
                          @RequestParam(required = false) String decidedBy,
                          @RequestParam(required = false) String from,
                          @RequestParam(required = false) String to,
                          @RequestParam(defaultValue = "0") int page,
                          Model model) {
        LocalDate fromDate = parseDate(from);
        LocalDate toDate = parseDate(to);
        var decisions = demo.decisions().stream()
                .filter(p -> p.status().equals("APPROVED") || p.status().equals("REJECTED"))
                .filter(p -> decision == null || decision.isBlank() || p.status().equals(decision))
                .filter(p -> decidedBy == null || decidedBy.isBlank()
                        || p.decidedBy().toLowerCase().contains(decidedBy.toLowerCase()))
                .filter(p -> fromDate == null || !decisionDate(p).isBefore(fromDate))
                .filter(p -> toDate == null || !decisionDate(p).isAfter(toDate))
                .toList();
        var decisionPage = new PageImpl<>(decisions, PageRequest.of(Math.max(page, 0), 3), decisions.size());
        model.addAttribute("payouts", decisionPage.getContent());
        model.addAttribute("page", decisionPage);
        model.addAttribute("selectedDecision", decision);
        model.addAttribute("selectedDecider", decidedBy);
        model.addAttribute("fromDate", from);
        model.addAttribute("toDate", to);
        return "approval/history";
    }

    @GetMapping("/officer/reconciliation")
    public String reconciliation(@RequestParam(required = false) String result,
                                 @RequestParam(defaultValue = "false") boolean neverRun, Model model) {
        var rows = List.of(
                new ReconciliationRow(1043, "PAYOUT-1043", new BigDecimal("850.00"),
                        new BigDecimal("850.00"), "MATCHED"),
                new ReconciliationRow(1038, "PAYOUT-1038", new BigDecimal("320.00"),
                        null, "MISSING"),
                new ReconciliationRow(1034, "PAYOUT-1034", new BigDecimal("500.00"),
                        new BigDecimal("450.00"), "MISMATCH"));
        model.addAttribute("reconciliationRows", rows.stream()
                .filter(row -> result == null || result.isBlank() || row.result().equals(result)).toList());
        model.addAttribute("selectedResult", result);
        model.addAttribute("adminView", currentUser.is(com.etiqa.dp.user.model.Role.ADMIN));
        model.addAttribute("neverRun", neverRun);
        return "approval/reconciliation";
    }

    @GetMapping("/officer/reconciliation/{id}")
    public String exceptionDetails(@PathVariable long id, Model model) {
        model.addAttribute("payout", demo.byId(id));
        model.addAttribute("result", id == 1038 ? "MISSING" : "MISMATCH");
        model.addAttribute("creditAmount", id == 1038 ? null : new java.math.BigDecimal("450.00"));
        model.addAttribute("creditDate", id == 1038 ? null : "7 Dec 2026, 10:05");
        model.addAttribute("creditReference", id == 1038 ? null : "WALLET-1034-1");
        return "approval/exception-detail";
    }

    @PostMapping("/officer/approvals/{id}/approve")
    public String previewApproval(@PathVariable long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: no approval or wallet credit was recorded.");
        return "redirect:/officer/approvals/" + id;
    }

    @PostMapping("/officer/approvals/{id}/reject")
    public String previewRejection(@PathVariable long id, @RequestParam String reason, RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: no decision was saved.");
        return "redirect:/officer/approvals/" + id;
    }

    @PostMapping("/officer/reconciliation/run")
    public String previewCheck(RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: sample reconciliation results are unchanged.");
        return "redirect:/officer/reconciliation";
    }

    @PostMapping("/officer/reconciliation/{id}/note")
    public String previewNote(@PathVariable long id, @RequestParam String note, RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: the note was not saved.");
        return "redirect:/officer/reconciliation/" + id;
    }

    @PostMapping("/officer/reconciliation/{id}/recheck")
    public String previewRecheck(@PathVariable long id, RedirectAttributes redirect) {
        redirect.addFlashAttribute("info", "Demo only: sample reconciliation results are unchanged.");
        return "redirect:/officer/reconciliation/" + id;
    }

    private LocalDate parseDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value);
    }

    private LocalDate decisionDate(Payout payout) {
        return LocalDateTime.parse(payout.decidedAt(), DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH))
                .toLocalDate();
    }
}
