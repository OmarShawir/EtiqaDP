package com.etiqa.dp.web;

import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.user.dto.RegisterForm;
import com.etiqa.dp.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** PG-01 Landing, PG-02 Login, PG-03 Register. */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) { this.userService = userService; }

    /** A logged-in user opening the landing page goes to their own home (DESIGN.md PG-01). */
    @GetMapping("/")
    public String landing(@AuthenticationPrincipal AppUserDetails user) {
        if (user == null) return "auth/landing";
        return switch (user.getRole()) {
            case CUSTOMER -> "redirect:/customer/home";
            case OFFICER -> "redirect:/officer/home";
            case ADMIN -> "redirect:/admin/home";
        };
    }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           RedirectAttributes ra) {
        if (result.hasErrors()) return "auth/register";
        try {
            userService.registerCustomer(form);
        } catch (BusinessRuleException ex) {
            if (ex.getMessage().contains("email")) result.rejectValue("email", "duplicate", ex.getMessage());
            else result.rejectValue("confirmPassword", "mismatch", ex.getMessage());
            return "auth/register";
        }
        ra.addFlashAttribute("success", "Account created. You can log in now.");
        return "redirect:/login";
    }
}
