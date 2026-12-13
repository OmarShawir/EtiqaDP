package com.etiqa.dp.user.service;

import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.user.dto.PasswordForm;
import com.etiqa.dp.user.dto.ProfileForm;
import com.etiqa.dp.user.dto.RegisterForm;
import com.etiqa.dp.user.dto.StaffForm;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.repository.UserRepository;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** M1 User Management (owner: Omar). Only Admin endpoints call the role and status methods. */
@Service
public class UserService {

    private static final String PASSWORD_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final WalletService wallets;
    private final AuditService audit;
    private final SessionRegistry sessions;

    public UserService(UserRepository users, PasswordEncoder encoder, WalletService wallets,
                       AuditService audit, SessionRegistry sessions) {
        this.users = users; this.encoder = encoder; this.wallets = wallets; this.audit = audit; this.sessions = sessions;
    }

    // ---------- registration and creation ----------

    /** Self-registration ALWAYS creates a CUSTOMER with an empty wallet (one transaction). */
    @Transactional
    public User registerCustomer(RegisterForm form) {
        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessRuleException("Passwords do not match.");
        }
        if (users.existsByEmailIgnoreCase(form.getEmail())) {
            throw new BusinessRuleException("This email is already registered.");
        }
        User user = create(form.getName(), form.getEmail(), form.getPhone(), form.getPassword(), Role.CUSTOMER);
        wallets.createWallet(user.getId());
        audit.log(user.getId(), "REGISTERED", "User", user.getId(), "Customer self-registration");
        return user;
    }

    /** Used by the seeder, registration and staff creation. */
    @Transactional
    public User create(String name, String email, String phone, String rawPassword, Role role) {
        User u = new User();
        u.setName(name.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setPhone(phone);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole(role);
        u.setActive(true);
        return users.save(u);
    }

    /** PG-15. Returns the created user and the temporary password, which is shown once and never stored in plain text. */
    @Transactional
    public CreatedStaff createStaff(StaffForm form, Long adminId) {
        if (form.getRole() == Role.CUSTOMER) {
            throw new BusinessRuleException("Staff accounts are Officer or Admin. Customers register themselves.");
        }
        if (users.existsByEmailIgnoreCase(form.getEmail())) {
            throw new BusinessRuleException("This email is already registered.");
        }
        String tempPassword = temporaryPassword();
        User u = create(form.getName(), form.getEmail(), null, tempPassword, form.getRole());
        audit.log(adminId, "STAFF_CREATED", "User", u.getId(), u.getEmail() + " as " + u.getRole());
        return new CreatedStaff(u, tempPassword);
    }

    public record CreatedStaff(User user, String temporaryPassword) {}

    // ---------- own profile ----------

    @Transactional(readOnly = true)
    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("User not found."));
    }

    @Transactional
    public User updateProfile(Long userId, ProfileForm form) {
        User u = get(userId);
        u.setName(form.getName().trim());
        u.setPhone(form.getPhone().trim());
        audit.log(userId, "PROFILE_UPDATED", "User", userId, null);
        return u;
    }

    @Transactional
    public void changePassword(Long userId, PasswordForm form) {
        User u = get(userId);
        if (!encoder.matches(form.getCurrentPassword(), u.getPasswordHash())) {
            throw new BusinessRuleException("Your current password is not correct.");
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessRuleException("The new passwords do not match.");
        }
        if (form.getNewPassword().equals(form.getCurrentPassword())) {
            throw new BusinessRuleException("Choose a new password that is different from the current one.");
        }
        u.setPasswordHash(encoder.encode(form.getNewPassword()));
        audit.log(userId, "PASSWORD_CHANGED", "User", userId, null);
    }

    // ---------- admin ----------

    /** PG-14. role and status ("ACTIVE" / "INACTIVE") are optional. */
    @Transactional(readOnly = true)
    public Page<User> search(String q, Role role, String status, int page) {
        String pattern = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        Boolean active = "ACTIVE".equals(status) ? Boolean.TRUE : "INACTIVE".equals(status) ? Boolean.FALSE : null;
        return users.search(pattern, role, active, PageRequest.of(Math.max(page, 0), 20));
    }

    /** FR-M1-07. An admin cannot change their own role (they could lock everyone out). */
    @Transactional
    public User changeRole(Long targetId, Role newRole, Long adminId) {
        if (targetId.equals(adminId)) {
            throw new BusinessRuleException("You can't change your own role.");
        }
        User u = get(targetId);
        if (u.getRole() == newRole) return u;
        Role old = u.getRole();
        u.setRole(newRole);
        if (newRole == Role.CUSTOMER) wallets.createWallet(u.getId());   // a customer always has a wallet
        audit.log(adminId, "ROLE_CHANGED", "User", u.getId(), old + " to " + newRole);
        endSessions(u.getId());   // the new role applies at the next login
        return u;
    }

    /** FR-M1-08. Never deletes. Deactivation also ends the user's open sessions. */
    @Transactional
    public User setActive(Long targetId, boolean active, Long adminId) {
        if (targetId.equals(adminId)) {
            throw new BusinessRuleException("You can't deactivate your own account.");
        }
        User u = get(targetId);
        if (u.isActive() == active) return u;
        u.setActive(active);
        audit.log(adminId, active ? "USER_REACTIVATED" : "USER_DEACTIVATED", "User", u.getId(), u.getEmail());
        if (!active) endSessions(u.getId());
        return u;
    }

    /** id -> name, for tables that show who did something (audit log). */
    @Transactional(readOnly = true)
    public Map<Long, String> namesByIds(Collection<Long> ids) {
        return users.findAllById(ids).stream().collect(Collectors.toMap(User::getId, User::getName, (a, b) -> a));
    }

    @Transactional(readOnly = true)
    public Map<Role, Long> countByRole() {
        return java.util.Arrays.stream(Role.values()).collect(Collectors.toMap(Function.identity(), users::countByRole));
    }

    @Transactional(readOnly = true)
    public long activeUserCount() { return users.countByActiveTrue(); }

    private void endSessions(Long userId) {
        sessions.getAllPrincipals().stream()
                .filter(p -> p instanceof AppUserDetails d && d.getId().equals(userId))
                .flatMap(p -> sessions.getAllSessions(p, false).stream())
                .forEach(SessionInformation::expireNow);
    }

    private static String temporaryPassword() {
        StringBuilder sb = new StringBuilder();
        while (sb.length() < 10) sb.append(PASSWORD_CHARS.charAt(RANDOM.nextInt(PASSWORD_CHARS.length())));
        // Guarantee the password rule (a letter and a number) whatever the random draw was.
        sb.append(PASSWORD_CHARS.charAt(RANDOM.nextInt(23)));                      // upper-case letter
        sb.append(PASSWORD_CHARS.charAt(46 + RANDOM.nextInt(8)));                  // digit 2-9
        return sb.toString();
    }
}
