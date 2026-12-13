package com.etiqa.dp.catalog.service;

import com.etiqa.dp.audit.AuditService;
import com.etiqa.dp.catalog.dto.ProductForm;
import com.etiqa.dp.catalog.model.*;
import com.etiqa.dp.catalog.repository.PolicyHistoryRepository;
import com.etiqa.dp.catalog.repository.PolicyRepository;
import com.etiqa.dp.catalog.repository.ProductRepository;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/**
 * M2 Policy and Product Catalog (owner: Omar).
 * Other modules use it through these methods, never through the repositories:
 *  - M3 payout form: {@link #activePoliciesOf(Long)} and {@link #isActivePolicyOf(Long, Long)}
 *  - M7 renew / buy: {@link #getActiveProduct(Long)}, {@link #getOwnPolicy(Long, Long)}
 */
@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final ProductRepository products;
    private final PolicyRepository policies;
    private final PolicyHistoryRepository history;
    private final AuditService audit;

    public CatalogService(ProductRepository products, PolicyRepository policies,
                          PolicyHistoryRepository history, AuditService audit) {
        this.products = products; this.policies = policies; this.history = history; this.audit = audit;
    }

    // ---------- products: customer side ----------

    public List<Product> activeProducts() { return products.findByActiveTrueOrderByNameAsc(); }

    /** Inactive products are hidden from customers: treated as not found. */
    public Product getActiveProduct(Long id) {
        return products.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product not found."));
    }

    // ---------- products: admin side ----------

    /** status: "ACTIVE", "INACTIVE" or null/blank for all. */
    public List<Product> searchProducts(String q, String status) {
        String pattern = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        Boolean active = "ACTIVE".equals(status) ? Boolean.TRUE : "INACTIVE".equals(status) ? Boolean.FALSE : null;
        return products.search(pattern, active);
    }

    public Product getProduct(Long id) {
        return products.findById(id).orElseThrow(() -> new NotFoundException("Product not found."));
    }

    public boolean isProductInUse(Long productId) { return policies.existsByProductId(productId); }

    @Transactional
    public Product createProduct(ProductForm form, Long actorId) {
        String name = form.getName().trim();
        if (products.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("A product with this name already exists.");
        }
        Product p = new Product();
        apply(p, form);
        products.save(p);
        audit.log(actorId, "PRODUCT_CREATED", "Product", p.getId(), p.getName());
        return p;
    }

    @Transactional
    public Product updateProduct(Long id, ProductForm form, Long actorId) {
        Product p = getProduct(id);
        if (products.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new BusinessRuleException("A product with this name already exists.");
        }
        apply(p, form);
        audit.log(actorId, "PRODUCT_UPDATED", "Product", p.getId(), p.getName());
        return p;
    }

    /** Deactivate instead of delete (FR-M2-03). Existing policies are not affected. */
    @Transactional
    public Product setProductActive(Long id, boolean active, Long actorId) {
        Product p = getProduct(id);
        if (p.isActive() == active) return p;
        p.setActive(active);
        audit.log(actorId, active ? "PRODUCT_REACTIVATED" : "PRODUCT_DEACTIVATED", "Product", p.getId(), p.getName());
        return p;
    }

    private void apply(Product p, ProductForm f) {
        p.setName(f.getName().trim());
        p.setType(f.getType());
        p.setDescription(f.getDescription() == null || f.getDescription().isBlank() ? null : f.getDescription().trim());
        p.setPremium(f.getPremium().setScale(2, RoundingMode.UNNECESSARY));
        p.setTermMonths(f.getTermMonths());
    }

    // ---------- policies ----------

    /** status: "ACTIVE", "DUE_SOON", "EXPIRED" or null/blank for all. */
    public List<Policy> policiesOf(Long customerId, String status) {
        List<Policy> all = policies.findByCustomer(customerId);
        if (status == null || status.isBlank()) return all;
        return all.stream().filter(p -> p.getDisplayStatus().equals(status)).toList();
    }

    /** A customer's own policy. Someone else's policy is "not found" (404), so its existence is not revealed. */
    public Policy getOwnPolicy(Long policyId, Long customerId) {
        return policies.findOwned(policyId, customerId)
                .orElseThrow(() -> new NotFoundException("Policy not found."));
    }

    public List<PolicyHistory> historyOf(Long policyId) {
        return history.findByPolicyIdOrderByEventDateDesc(policyId);
    }

    /** The customer's active policy for this product, if any (PG-21 shows Renew instead of Buy). */
    public Optional<Policy> activePolicyFor(Long customerId, Long productId) {
        return policies.findByCustomerAndStatus(customerId, PolicyStatus.ACTIVE).stream()
                .filter(p -> p.getProduct().getId().equals(productId)).findFirst();
    }

    /** FR-M2-08: policies an officer may choose on the payout form for the selected customer. */
    public List<Policy> activePoliciesOf(Long customerId) {
        return policies.findByCustomerAndStatus(customerId, PolicyStatus.ACTIVE);
    }

    /** FR-M3-05 check for M3: the policy exists, is active and belongs to this customer. */
    public boolean isActivePolicyOf(Long policyId, Long customerId) {
        return policies.findOwned(policyId, customerId).map(p -> p.getStatus() == PolicyStatus.ACTIVE).orElse(false);
    }

    public long activeProductCount() { return products.countByActiveTrue(); }

    public long activePolicyCount() { return policies.countByStatus(PolicyStatus.ACTIVE); }
}
