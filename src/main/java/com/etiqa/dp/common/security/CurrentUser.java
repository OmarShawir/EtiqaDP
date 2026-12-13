package com.etiqa.dp.common.security;

import com.etiqa.dp.user.model.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Use this in services/controllers instead of reading the security context yourself.
 *   Long me = currentUser.id();
 * Ownership rule: a customer's record is only returned if record.customerId == currentUser.id().
 */
@Component
public class CurrentUser {

    public AppUserDetails get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserDetails details)) {
            throw new AccessDeniedException("Not logged in");
        }
        return details;
    }

    public Long id() { return get().getId(); }
    public Role role() { return get().getRole(); }
    public boolean is(Role role) { return get().getRole() == role; }
}
