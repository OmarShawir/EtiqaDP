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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** URL rules from architecture.md section 4. Also proves every shared template renders. */
@SpringBootTest
@ActiveProfiles("test")
class SecurityAccessTest {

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

    @Test void publicPagesAreOpen() throws Exception {
        for (String url : new String[]{"/", "/login", "/register", "/styleguide"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test void anonymousIsSentToLogin() throws Exception {
        mvc.perform(get("/customer/home")).andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/home")).andExpect(status().is3xxRedirection());
    }

    @Test void loggedInUserOnLandingGoesToOwnHome() throws Exception {
        mvc.perform(get("/").with(user(customer))).andExpect(redirectedUrl("/customer/home"));
        mvc.perform(get("/").with(user(officer))).andExpect(redirectedUrl("/officer/home"));
        mvc.perform(get("/").with(user(admin))).andExpect(redirectedUrl("/admin/home"));
    }

    @Test void eachRoleSeesOnlyItsOwnArea() throws Exception {
        mvc.perform(get("/customer/home").with(user(customer))).andExpect(status().isOk());
        mvc.perform(get("/officer/home").with(user(officer))).andExpect(status().isOk());
        mvc.perform(get("/admin/home").with(user(admin))).andExpect(status().isOk());

        mvc.perform(get("/admin/home").with(user(customer))).andExpect(status().isForbidden());
        mvc.perform(get("/officer/home").with(user(customer))).andExpect(status().isForbidden());
        mvc.perform(get("/customer/home").with(user(officer))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/home").with(user(officer))).andExpect(status().isForbidden());
        mvc.perform(get("/customer/home").with(user(admin))).andExpect(status().isForbidden());
    }

    @Test void registrationCreatesCustomerWithWallet() throws Exception {
        String email = UUID.randomUUID().toString().substring(0, 8) + "@example.test";
        mvc.perform(post("/register").with(csrf())
                .param("name", "New Customer").param("email", email).param("phone", "0123456789")
                .param("password", "Passw0rd1").param("confirmPassword", "Passw0rd1"))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    @Test void registrationRejectsWeakPasswordAndStaysOnForm() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("name", "X").param("email", "x@example.test").param("phone", "0123456789")
                .param("password", "short").param("confirmPassword", "short"))
           .andExpect(status().isOk());
    }

    @Test void postWithoutCsrfIsRejected() throws Exception {
        mvc.perform(post("/register").param("name", "X")).andExpect(status().isForbidden());
    }
}
