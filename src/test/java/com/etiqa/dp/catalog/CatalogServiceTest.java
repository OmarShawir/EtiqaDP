package com.etiqa.dp.catalog;

import com.etiqa.dp.catalog.dto.ProductForm;
import com.etiqa.dp.catalog.model.*;
import com.etiqa.dp.catalog.repository.PolicyRepository;
import com.etiqa.dp.catalog.service.CatalogService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** M2 rules: inactive products hidden, unique names, ownership of policies, due-soon status, lookup for M3. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CatalogServiceTest {

    @Autowired CatalogService catalog;
    @Autowired PolicyRepository policies;
    @Autowired UserService users;

    User aisha, daniel;
    Long adminId;

    @BeforeEach
    void setUp() {
        aisha = user(Role.CUSTOMER);
        daniel = user(Role.CUSTOMER);
        adminId = user(Role.ADMIN).getId();
    }

    private User user(Role role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return users.create("User " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", role);
    }

    private ProductForm form(String name, String premium) {
        ProductForm f = new ProductForm();
        f.setName(name); f.setType(ProductType.INSURANCE); f.setPremium(new BigDecimal(premium)); f.setTermMonths(12);
        return f;
    }

    private Policy policy(User owner, Product product, LocalDate renewal) {
        String no = "POL-T-" + UUID.randomUUID().toString().substring(0, 8);
        return policies.save(new Policy(no, owner, product, renewal.minusYears(1), renewal, product.getPremium()));
    }

    @Test
    void inactiveProductIsHiddenFromCustomers() {
        Product p = catalog.createProduct(form("Hidden Plan " + UUID.randomUUID(), "50.00"), adminId);
        catalog.setProductActive(p.getId(), false, adminId);

        assertThat(catalog.activeProducts()).extracting(Product::getId).doesNotContain(p.getId());
        assertThatThrownBy(() -> catalog.getActiveProduct(p.getId())).isInstanceOf(NotFoundException.class);
    }

    @Test
    void productNamesAreUniqueIgnoringCase() {
        String name = "Unique Plan " + UUID.randomUUID();
        catalog.createProduct(form(name, "10.00"), adminId);
        assertThatThrownBy(() -> catalog.createProduct(form(name.toUpperCase(), "20.00"), adminId))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void anotherCustomersPolicyIsNotFound() {
        Product p = catalog.createProduct(form("Own Plan " + UUID.randomUUID(), "100.00"), adminId);
        Policy aishas = policy(aisha, p, LocalDate.now().plusMonths(6));

        assertThat(catalog.getOwnPolicy(aishas.getId(), aisha.getId()).getId()).isEqualTo(aishas.getId());
        assertThatThrownBy(() -> catalog.getOwnPolicy(aishas.getId(), daniel.getId())).isInstanceOf(NotFoundException.class);
    }

    @Test
    void policyDueWithinThirtyDaysShowsDueSoon() {
        Product p = catalog.createProduct(form("Soon Plan " + UUID.randomUUID(), "100.00"), adminId);
        assertThat(policy(aisha, p, LocalDate.now().plusDays(10)).getDisplayStatus()).isEqualTo("DUE_SOON");
        assertThat(policy(aisha, p, LocalDate.now().plusDays(90)).getDisplayStatus()).isEqualTo("ACTIVE");
        assertThat(catalog.policiesOf(aisha.getId(), "DUE_SOON")).hasSize(1);
    }

    @Test
    void payoutLookupReturnsOnlyTheCustomersActivePolicies() {
        Product p = catalog.createProduct(form("Lookup Plan " + UUID.randomUUID(), "100.00"), adminId);
        Policy active = policy(aisha, p, LocalDate.now().plusMonths(6));
        Policy expired = policy(aisha, p, LocalDate.now().minusDays(1));
        expired.setStatus(PolicyStatus.EXPIRED);
        Policy other = policy(daniel, p, LocalDate.now().plusMonths(6));

        assertThat(catalog.activePoliciesOf(aisha.getId())).extracting(Policy::getId).containsExactly(active.getId());
        assertThat(catalog.isActivePolicyOf(active.getId(), aisha.getId())).isTrue();
        assertThat(catalog.isActivePolicyOf(expired.getId(), aisha.getId())).isFalse();
        assertThat(catalog.isActivePolicyOf(other.getId(), aisha.getId())).isFalse();
    }
}
