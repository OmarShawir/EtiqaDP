package com.etiqa.dp.common.config;

import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.notification.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Puts navbar data into every page model, so templates never need Spring Security tags. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final NotificationService notifications;

    public GlobalModelAdvice(NotificationService notifications) { this.notifications = notifications; }

    @ModelAttribute("currentRole")
    public String currentRole(@AuthenticationPrincipal AppUserDetails user) {
        return user == null ? null : user.getRole().name();
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(@AuthenticationPrincipal AppUserDetails user) {
        return user == null ? null : user.getName();
    }

    @ModelAttribute("unreadCount")
    public Long unreadCount(@AuthenticationPrincipal AppUserDetails user) {
        return user == null ? 0L : notifications.unreadCount(user.getId());
    }
}
