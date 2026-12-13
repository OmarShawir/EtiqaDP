package com.etiqa.dp.donation.controller;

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

/** M8 admin pages: PG-80, PG-81 and PG-86. */
@Controller
@RequestMapping("/admin")
public class AdminDonationController {

    public record CauseRow(DonationSampleData.Cause cause, BigDecimal total) { }

    public record CauseTotal(String name, int count, BigDecimal total) { }

    private final DonationSampleData data;

    public AdminDonationController(DonationSampleData data) {
        this.data = data;
    }

    // ---- PG-80 ----
    @GetMapping("/causes")
    public String causes(@RequestParam(required = false) String status, Model model) {
        List<CauseRow> rows = data.causes().stream()
                .filter(c -> status == null || status.isBlank() || c.status().equals(status))
                .map(c -> new CauseRow(c, data.total(data.donations().stream()
                        .filter(d -> d.causeId().equals(c.id())).toList())))
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("status", status);
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        return "donation/causes";
    }

    // ---- PG-81 ----
    @GetMapping("/causes/new")
    public String addForm(Model model) {
        model.addAttribute("form", new CauseForm());
        model.addAttribute("causeId", null);
        return "donation/cause-form";
    }

    @GetMapping("/causes/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        DonationSampleData.Cause cause = data.cause(id);
        CauseForm form = new CauseForm();
        form.setName(cause.name());
        form.setDescription(cause.description());
        form.setActive(cause.active());
        model.addAttribute("form", form);
        model.addAttribute("causeId", id);
        return "donation/cause-form";
    }

    @PostMapping("/causes/new")
    public String add(@ModelAttribute("form") CauseForm form, BindingResult result,
                      Model model, RedirectAttributes ra) {
        return save(null, form, result, model, ra);
    }

    @PostMapping("/causes/{id}/edit")
    public String edit(@PathVariable Long id, @ModelAttribute("form") CauseForm form, BindingResult result,
                       Model model, RedirectAttributes ra) {
        data.cause(id);
        return save(id, form, result, model, ra);
    }

    @PostMapping("/causes/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes ra) {
        DonationSampleData.Cause cause = data.cause(id);
        data.saveCause(id, cause.name(), cause.description(), false);
        ra.addFlashAttribute("success", "Cause deactivated.");
        return "redirect:/admin/causes";
    }

    // ---- PG-86 ----
    @GetMapping("/donations")
    public String report(@RequestParam(required = false) Long causeId,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                         Model model) {
        List<DonationSampleData.Donation> rows = data.donations().stream()
                .filter(d -> causeId == null || d.causeId().equals(causeId))
                .filter(d -> from == null || !d.date().isBefore(from))
                .filter(d -> to == null || !d.date().isAfter(to))
                .sorted(Comparator.comparing(DonationSampleData.Donation::date).reversed())
                .toList();
        List<CauseTotal> byCause = data.causes().stream()
                .map(c -> {
                    List<DonationSampleData.Donation> own = rows.stream()
                            .filter(d -> d.causeId().equals(c.id())).toList();
                    return new CauseTotal(c.name(), own.size(), data.total(own));
                })
                .filter(t -> t.count() > 0)
                .sorted(Comparator.comparing(CauseTotal::total).reversed())
                .toList();
        model.addAttribute("rows", rows);
        model.addAttribute("byCause", byCause);
        model.addAttribute("total", data.total(rows));
        model.addAttribute("topCause", byCause.isEmpty() ? "None" : byCause.get(0).name());
        model.addAttribute("page", new PageImpl<>(rows, PageRequest.of(0, 20), rows.size()));
        model.addAttribute("causes", data.causes());
        model.addAttribute("causeId", causeId);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "donation/report";
    }

    private String save(Long id, CauseForm form, BindingResult result, Model model, RedirectAttributes ra) {
        String name = form.getName() == null ? "" : form.getName().trim();
        String description = form.getDescription() == null ? "" : form.getDescription().trim();
        if (name.isEmpty()) {
            result.rejectValue("name", "required", "Enter a name for the cause.");
        } else if (data.causes().stream().anyMatch(c -> c.name().equalsIgnoreCase(name) && !c.id().equals(id))) {
            result.rejectValue("name", "duplicate", "A cause with this name already exists.");
        }
        if (description.isEmpty()) {
            result.rejectValue("description", "required", "Enter a short description.");
        } else if (description.length() > 300) {
            result.rejectValue("description", "length", "Use 300 characters or fewer.");
        }
        if (result.hasErrors()) {
            model.addAttribute("causeId", id);
            return "donation/cause-form";
        }
        data.saveCause(id, name, description, form.isActive());
        ra.addFlashAttribute("success", "Cause saved.");
        return "redirect:/admin/causes";
    }
}
