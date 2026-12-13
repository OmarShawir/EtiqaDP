package com.etiqa.dp.user.controller;

import com.etiqa.dp.audit.AuditLog;
import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.security.CurrentUser;
import com.etiqa.dp.user.dto.PasswordForm;
import com.etiqa.dp.user.dto.ProfileForm;
import com.etiqa.dp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** PG-10 My profile, PG-11 Edit profile, PG-12 Change password, PG-13 My activity. Any logged-in user, own data only. */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final AuditService audit;
    private final CurrentUser currentUser;

    public ProfileController(UserService userService, AuditService audit, CurrentUser currentUser) {
        this.userService = userService; this.audit = audit; this.currentUser = currentUser;
    }

    @GetMapping
    public String profile(Model model) {
        model.addAttribute("user", userService.get(currentUser.id()));
        return "user/profile";
    }

    @GetMapping("/edit")
    public String editForm(Model model) {
        model.addAttribute("user", userService.get(currentUser.id()));
        model.addAttribute("form", ProfileForm.from(userService.get(currentUser.id())));
        return "user/profile-edit";
    }

    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("form") ProfileForm form, BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("user", userService.get(currentUser.id()));
            return "user/profile-edit";
        }
        userService.updateProfile(currentUser.id(), form);
        ra.addFlashAttribute("success", "Profile updated.");
        return "redirect:/profile";
    }

    @GetMapping("/password")
    public String passwordForm(Model model) {
        model.addAttribute("form", new PasswordForm());
        return "user/password";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute("form") PasswordForm form, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "user/password";
        try {
            userService.changePassword(currentUser.id(), form);
        } catch (BusinessRuleException ex) {
            String field = ex.getMessage().contains("current password") ? "currentPassword"
                    : ex.getMessage().contains("do not match") ? "confirmPassword" : "newPassword";
            result.rejectValue(field, "invalid", ex.getMessage());
            return "user/password";
        }
        ra.addFlashAttribute("success", "Password changed.");
        return "redirect:/profile";
    }

    @GetMapping("/activity")
    public String activity(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<AuditLog> entries = audit.activityOf(currentUser.id(), page, 20);
        model.addAttribute("page", entries);
        return "user/activity";
    }
}
