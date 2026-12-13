package com.etiqa.dp.user.service;

import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.user.dto.RegisterForm;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.repository.UserRepository;
import com.etiqa.dp.wallet.service.WalletService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final WalletService wallets;
    private final AuditService audit;

    public UserService(UserRepository users, PasswordEncoder encoder, WalletService wallets, AuditService audit) {
        this.users = users; this.encoder = encoder; this.wallets = wallets; this.audit = audit;
    }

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

    /** Used by the seeder and by Admin "Create staff" (PG-15). */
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
}
