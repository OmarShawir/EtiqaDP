package com.etiqa.dp.security;

import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Every M1 page (PG-10 to PG-17) renders for its role and is refused for the others.
 * Not @Transactional on purpose: views render after the transaction, as in the real app (open-in-view=false).
 */
@SpringBootTest
@ActiveProfiles("test")
class M1PagesTest {

    @Autowired WebApplicationContext context;
    @Autowired UserService users;
    @Autowired WalletService wallets;

    MockMvc mvc;
    AppUserDetails customer, officer, admin;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        customer = principal(Role.CUSTOMER);
        officer = principal(Role.OFFICER);
        admin = principal(Role.ADMIN);
    }

    private AppUserDetails principal(Role role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        User u = users.create(role + " " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", role);
        if (role == Role.CUSTOMER) wallets.createWallet(u.getId());
        return new AppUserDetails(u);
    }

    @Test
    void profilePagesRenderForEveryRole() throws Exception {
        for (AppUserDetails who : new AppUserDetails[]{customer, officer, admin}) {
            for (String url : new String[]{"/profile", "/profile/edit", "/profile/password", "/profile/activity"}) {
                mvc.perform(get(url).with(user(who))).andExpect(status().isOk());
            }
        }
        mvc.perform(post("/profile/edit").with(user(customer)).with(csrf()).param("name", "Renamed Customer").param("phone", "0129998888"))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/profile"));
        mvc.perform(post("/profile/password").with(user(customer)).with(csrf())
                .param("currentPassword", "wrong-pass1").param("newPassword", "NewPass123").param("confirmPassword", "NewPass123"))
           .andExpect(status().isOk()).andExpect(content().string(containsString("current password is not correct")));
        mvc.perform(get("/profile/activity").with(user(customer))).andExpect(content().string(containsString("Updated profile")));
    }

    @Test
    void adminUserAndAuditPagesRender() throws Exception {
        mvc.perform(get("/admin/users").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/users?q=etiqadp&role=CUSTOMER&status=ACTIVE").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/users/new").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/users/" + customer.getId()).with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/users/" + admin.getId()).with(user(admin))).andExpect(status().isOk())
           .andExpect(content().string(containsString("deactivate your own account")));
        mvc.perform(get("/admin/audit").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/audit?user=etiqadp&action=LOGGED_IN&from=2026-01-01&to=2026-12-31").with(user(admin))).andExpect(status().isOk());

        mvc.perform(post("/admin/users").with(user(admin)).with(csrf())
                .param("name", "New Officer").param("email", UUID.randomUUID().toString().substring(0, 8) + "@etiqadp.test").param("role", "OFFICER"))
           .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("tempPassword"));
        mvc.perform(post("/admin/users/" + officer.getId() + "/deactivate").with(user(admin)).with(csrf()))
           .andExpect(status().is3xxRedirection());
    }

    @Test
    void wrongRolesAreRefused() throws Exception {
        for (String url : new String[]{"/admin/users", "/admin/audit", "/admin/users/new"}) {
            mvc.perform(get(url).with(user(customer))).andExpect(status().isForbidden());
            mvc.perform(get(url).with(user(officer))).andExpect(status().isForbidden());
        }
        mvc.perform(post("/admin/users/" + officer.getId() + "/role").with(user(customer)).with(csrf()).param("role", "ADMIN"))
           .andExpect(status().isForbidden());
    }
}
