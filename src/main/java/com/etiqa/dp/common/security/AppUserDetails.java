package com.etiqa.dp.common.security;

import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public class AppUserDetails implements UserDetails {

    private final Long id;
    private final String name;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final boolean active;

    public AppUserDetails(User u) {
        this.id = u.getId(); this.name = u.getName(); this.email = u.getEmail();
        this.passwordHash = u.getPasswordHash(); this.role = u.getRole(); this.active = u.isActive();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Role getRole() { return role; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
    @Override public boolean isEnabled() { return active; }

    /** Same user = same id. The session registry relies on this to find all sessions of one user. */
    @Override public boolean equals(Object o) {
        return o instanceof AppUserDetails other && id != null && id.equals(other.id);
    }
    @Override public int hashCode() { return id == null ? 0 : id.hashCode(); }
}
