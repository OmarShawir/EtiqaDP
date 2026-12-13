package com.etiqa.dp.user;

import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.user.dto.PasswordForm;
import com.etiqa.dp.user.dto.StaffForm;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** M1 rules: password change, staff creation, role changes and deactivation by an Admin. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {

    @Autowired UserService users;
    @Autowired WalletService wallets;
    @Autowired PasswordEncoder encoder;

    private User user(Role role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return users.create("User " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", role);
    }

    private PasswordForm passwordForm(String current, String next, String confirm) {
        PasswordForm f = new PasswordForm();
        f.setCurrentPassword(current); f.setNewPassword(next); f.setConfirmPassword(confirm);
        return f;
    }

    @Test
    void passwordChangeNeedsTheCurrentPassword() {
        User u = user(Role.CUSTOMER);
        assertThatThrownBy(() -> users.changePassword(u.getId(), passwordForm("wrong-1", "NewPass123", "NewPass123")))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("current password");
        assertThatThrownBy(() -> users.changePassword(u.getId(), passwordForm("Etiqa@2026", "NewPass123", "Other123")))
                .isInstanceOf(BusinessRuleException.class);

        users.changePassword(u.getId(), passwordForm("Etiqa@2026", "NewPass123", "NewPass123"));
        assertThat(encoder.matches("NewPass123", users.get(u.getId()).getPasswordHash())).isTrue();
    }

    @Test
    void staffAccountGetsAWorkingTemporaryPasswordAndNeverTheCustomerRole() {
        Long adminId = user(Role.ADMIN).getId();
        StaffForm f = new StaffForm();
        f.setName("New Officer"); f.setEmail(UUID.randomUUID().toString().substring(0, 8) + "@etiqadp.test"); f.setRole(Role.OFFICER);

        UserService.CreatedStaff created = users.createStaff(f, adminId);
        assertThat(created.user().getRole()).isEqualTo(Role.OFFICER);
        assertThat(created.temporaryPassword()).matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");
        assertThat(encoder.matches(created.temporaryPassword(), created.user().getPasswordHash())).isTrue();

        f.setEmail("other-" + f.getEmail()); f.setRole(Role.CUSTOMER);
        assertThatThrownBy(() -> users.createStaff(f, adminId)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void adminCannotDemoteOrDeactivateThemselves() {
        Long adminId = user(Role.ADMIN).getId();
        assertThatThrownBy(() -> users.changeRole(adminId, Role.OFFICER, adminId)).isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> users.setActive(adminId, false, adminId)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void deactivateAndReactivateKeepsTheRecord() {
        Long adminId = user(Role.ADMIN).getId();
        User target = user(Role.OFFICER);
        users.setActive(target.getId(), false, adminId);
        assertThat(users.get(target.getId()).isActive()).isFalse();
        users.setActive(target.getId(), true, adminId);
        assertThat(users.get(target.getId()).isActive()).isTrue();
    }

    @Test
    void changingAStaffMemberToCustomerGivesThemAWallet() {
        Long adminId = user(Role.ADMIN).getId();
        User officer = user(Role.OFFICER);
        users.changeRole(officer.getId(), Role.CUSTOMER, adminId);
        assertThat(users.get(officer.getId()).getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(wallets.getBalance(officer.getId())).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
