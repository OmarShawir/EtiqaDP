package com.etiqa.dp.security;

import com.etiqa.dp.catalog.model.*;
import com.etiqa.dp.catalog.repository.PolicyHistoryRepository;
import com.etiqa.dp.catalog.repository.PolicyRepository;
import com.etiqa.dp.catalog.repository.ProductRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Every M2 page (PG-20 to PG-26) renders for its role and is refused for the others.
 * Not @Transactional on purpose: views render after the transaction, as in the real app (open-in-view=false).
 */
@SpringBootTest
@ActiveProfiles("test")
class CatalogPagesTest {

    @Autowired WebApplicationContext context;
    @Autowired UserService users;
    @Autowired WalletService wallets;
    @Autowired ProductRepository products;
    @Autowired PolicyRepository policies;
    @Autowired PolicyHistoryRepository history;

    MockMvc mvc;
    User customerUser;
    AppUserDetails customer, otherCustomer, officer, admin;
    Product product;
    Policy policy;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        customerUser = newUser(Role.CUSTOMER);
        customer = new AppUserDetails(customerUser);
        otherCustomer = new AppUserDetails(newUser(Role.CUSTOMER));
        officer = new AppUserDetails(newUser(Role.OFFICER));
        admin = new AppUserDetails(newUser(Role.ADMIN));

        product = new Product();
        product.setName("Page Test Plan " + UUID.randomUUID());
        product.setType(ProductType.TAKAFUL);
        product.setPremium(new BigDecimal("100.00"));
        product.setDescription("Cover used by the page test.");
        product = products.save(product);
        policy = policies.save(new Policy("POL-P-" + UUID.randomUUID().toString().substring(0, 8), customerUser, product,
                LocalDate.now().minusYears(1).plusDays(10), LocalDate.now().plusDays(10), product.getPremium()));
        history.save(new PolicyHistory(policy, PolicyEvent.PURCHASED, product.getPremium(), LocalDateTime.now().minusYears(1), "TEST-1"));
    }

    private User newUser(Role role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        User u = users.create(role + " " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", role);
        if (role == Role.CUSTOMER) wallets.createWallet(u.getId());
        return u;
    }

    @Test
    void customerCatalogPagesRender() throws Exception {
        mvc.perform(get("/customer/products").with(user(customer))).andExpect(status().isOk())
           .andExpect(content().string(containsString(product.getName())));
        mvc.perform(get("/customer/products/" + product.getId()).with(user(customer))).andExpect(status().isOk())
           .andExpect(content().string(containsString("Renew")));
        mvc.perform(get("/customer/policies").with(user(customer))).andExpect(status().isOk())
           .andExpect(content().string(containsString(policy.getPolicyNumber())));
        mvc.perform(get("/customer/policies?status=DUE_SOON").with(user(customer))).andExpect(status().isOk())
           .andExpect(content().string(containsString(policy.getPolicyNumber())));
        mvc.perform(get("/customer/policies/" + policy.getId()).with(user(customer))).andExpect(status().isOk())
           .andExpect(content().string(containsString("TEST-1")));
    }

    @Test
    void anotherCustomersPolicyIsA404() throws Exception {
        mvc.perform(get("/customer/policies/" + policy.getId()).with(user(otherCustomer))).andExpect(status().isNotFound());
    }

    @Test
    void inactiveProductIsA404ForCustomers() throws Exception {
        product.setActive(false);
        products.save(product);
        mvc.perform(get("/customer/products/" + product.getId()).with(user(customer))).andExpect(status().isNotFound());
    }

    @Test
    void adminProductPagesRenderAndValidate() throws Exception {
        mvc.perform(get("/admin/products").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/products?status=INACTIVE&q=plan").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/products/new").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/admin/products/" + product.getId() + "/edit").with(user(admin))).andExpect(status().isOk());

        // invalid premium stays on the form with a message
        mvc.perform(post("/admin/products").with(user(admin)).with(csrf())
                .param("name", "Bad Plan").param("type", "INSURANCE").param("premium", "-5").param("termMonths", "12"))
           .andExpect(status().isOk()).andExpect(content().string(containsString("Premium must be greater than zero.")));
        // valid one is saved and redirects
        mvc.perform(post("/admin/products").with(user(admin)).with(csrf())
                .param("name", "Good Plan " + UUID.randomUUID()).param("type", "TAKAFUL").param("premium", "75.50").param("termMonths", "12"))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/admin/products"));
        mvc.perform(post("/admin/products/" + product.getId() + "/deactivate").with(user(admin)).with(csrf()))
           .andExpect(status().is3xxRedirection());
    }

    @Test
    void wrongRolesAreRefused() throws Exception {
        mvc.perform(get("/customer/products").with(user(officer))).andExpect(status().isForbidden());
        mvc.perform(get("/customer/policies").with(user(admin))).andExpect(status().isForbidden());
        for (String url : new String[]{"/admin/products", "/admin/products/new"}) {
            mvc.perform(get(url).with(user(customer))).andExpect(status().isForbidden());
            mvc.perform(get(url).with(user(officer))).andExpect(status().isForbidden());
        }
    }
}
