package com.etiqa.dp.user.controller;

import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.user.dto.StaffForm;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** PG-14 Users, PG-15 Create staff, PG-16 User details. Admin only (URL rule /admin/**). */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;
    private final AuditService audit;
    private final CurrentUser currentUser;

    public AdminUserController(UserService userService, AuditService audit, CurrentUser currentUser) {
        this.userService = userService; this.audit = audit; this.currentUser = currentUser;
    }

    @ModelAttribute("roles")
    public Role[] roles() { return Role.values(); }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) Role role,
                       @RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("page", userService.search(q, role, status, page));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("role", role == null ? "" : role.name());
        model.addAttribute("status", status == null ? "" : status);
        return "user/admin-users";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new StaffForm());
        return "user/admin-user-new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") StaffForm form, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "user/admin-user-new";
        UserService.CreatedStaff created;
        try {
            created = userService.createStaff(form, currentUser.id());
        } catch (BusinessRuleException ex) {
            result.rejectValue(ex.getMessage().contains("email") ? "email" : "role", "invalid", ex.getMessage());
            return "user/admin-user-new";
        }
        ra.addFlashAttribute("success", "Account created. Share the temporary password securely.");
        ra.addFlashAttribute("tempPassword", created.temporaryPassword());
        return "redirect:/admin/users/" + created.user().getId();
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        User user = userService.get(id);
        model.addAttribute("user", user);
        model.addAttribute("isSelf", id.equals(currentUser.id()));
        model.addAttribute("lastLogin", audit.lastLogin(id).orElse(null));
        model.addAttribute("activity", audit.activityOf(id, 0, 10).getContent());
        return "user/admin-user-detail";
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role, RedirectAttributes ra) {
        userService.changeRole(id, role, currentUser.id());
        ra.addFlashAttribute("success", "Role changed. It applies the next time the user logs in.");
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes ra) {
        userService.setActive(id, false, currentUser.id());
        ra.addFlashAttribute("success", "User deactivated. They have been logged out and can't log in.");
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id, RedirectAttributes ra) {
        userService.setActive(id, true, currentUser.id());
        ra.addFlashAttribute("success", "User reactivated. They can log in again.");
        return "redirect:/admin/users/" + id;
    }
}
