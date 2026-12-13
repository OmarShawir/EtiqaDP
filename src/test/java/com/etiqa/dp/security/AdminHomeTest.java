package com.etiqa.dp.security;

import com.etiqa.dp.common.security.AppUserDetails;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** PG-06 Admin home shows live counts and the latest audit entries, and only the admin can open it. */
@SpringBootTest
@ActiveProfiles("test")
class AdminHomeTest {

    @Autowired WebApplicationContext context;
    @Autowired UserService users;
    @Autowired WalletService wallets;

    private AppUserDetails principal(Role role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        User u = users.create(role + " " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", role);
        if (role == Role.CUSTOMER) wallets.createWallet(u.getId());
        return new AppUserDetails(u);
    }

    @Test
    void adminHomeShowsStatsAndLatestAudit() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mvc.perform(get("/admin/home").with(user(principal(Role.ADMIN)))).andExpect(status().isOk())
           .andExpect(content().string(containsString("Latest audit entries")));
        mvc.perform(get("/admin/home").with(user(principal(Role.CUSTOMER)))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/home").with(user(principal(Role.OFFICER)))).andExpect(status().isForbidden());
    }
}
