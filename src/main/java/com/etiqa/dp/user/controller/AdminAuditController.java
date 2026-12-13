package com.etiqa.dp.user.controller;

import com.etiqa.dp.audit.AuditLog;
import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.stream.Collectors;

/** PG-17 Audit log. Read-only: there is no edit or delete anywhere. */
@Controller
public class AdminAuditController {

    private final AuditService audit;
    private final UserService userService;

    public AdminAuditController(AuditService audit, UserService userService) {
        this.audit = audit; this.userService = userService;
    }

    @GetMapping("/admin/audit")
    public String auditLog(@RequestParam(required = false) String user,
                           @RequestParam(required = false) String action,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        Page<AuditLog> entries = audit.search(user, action, from, to, page, 50);
        model.addAttribute("page", entries);
        model.addAttribute("names", userService.namesByIds(
                entries.getContent().stream().map(AuditLog::getActorId).filter(java.util.Objects::nonNull).collect(Collectors.toSet())));
        model.addAttribute("actions", audit.actions());
        model.addAttribute("user", user == null ? "" : user);
        model.addAttribute("action", action == null ? "" : action);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        // Pagination keeps the filters in the query string.
        model.addAttribute("baseUrl", UriComponentsBuilder.fromPath("/admin/audit")
                .queryParamIfPresent("user", java.util.Optional.ofNullable(user).filter(s -> !s.isBlank()))
                .queryParamIfPresent("action", java.util.Optional.ofNullable(action).filter(s -> !s.isBlank()))
                .queryParamIfPresent("from", java.util.Optional.ofNullable(from))
                .queryParamIfPresent("to", java.util.Optional.ofNullable(to))
                .build().toUriString());
        return "user/admin-audit";
    }
}
