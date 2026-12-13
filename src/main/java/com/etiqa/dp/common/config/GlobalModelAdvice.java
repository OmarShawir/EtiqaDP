package com.etiqa.dp.common.config;

import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.notification.NotificationService;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Puts navbar data into every page model, so templates never need Spring Security tags. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final NotificationService notifications;
    private final UserRepository users;

    public GlobalModelAdvice(NotificationService notifications, UserRepository users) {
        this.notifications = notifications; this.users = users;
    }

    @ModelAttribute("currentRole")
    public String currentRole(@AuthenticationPrincipal AppUserDetails user) {
        return user == null ? null : user.getRole().name();
    }

    @ModelAttribute("currentUserName")
    public String currentUserName(@AuthenticationPrincipal AppUserDetails user) {
        // Read from the database, so a name changed on "Edit profile" shows at once (the session copy is older).
        return user == null ? null : users.findById(user.getId()).map(User::getName).orElse(user.getName());
    }

    @ModelAttribute("unreadCount")
    public Long unreadCount(@AuthenticationPrincipal AppUserDetails user) {
        return user == null ? 0L : notifications.unreadCount(user.getId());
    }
}
