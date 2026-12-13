package com.etiqa.dp.catalog.controller;

import com.etiqa.dp.catalog.model.Policy;
import com.etiqa.dp.catalog.service.CatalogService;
import com.etiqa.dp.common.security.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** PG-20 to PG-23: products and the customer's own policies. */
@Controller
@RequestMapping("/customer")
public class CustomerCatalogController {

    private final CatalogService catalog;
    private final CurrentUser currentUser;

    public CustomerCatalogController(CatalogService catalog, CurrentUser currentUser) {
        this.catalog = catalog; this.currentUser = currentUser;
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", catalog.activeProducts());
        return "catalog/products";
    }

    @GetMapping("/products/{id}")
    public String product(@PathVariable Long id, Model model) {
        model.addAttribute("product", catalog.getActiveProduct(id));
        model.addAttribute("ownedPolicy", catalog.activePolicyFor(currentUser.id(), id).orElse(null));
        return "catalog/product-detail";
    }

    @GetMapping("/policies")
    public String policies(@RequestParam(required = false) String status, Model model) {
        model.addAttribute("policies", catalog.policiesOf(currentUser.id(), status));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("dueSoonDays", Policy.DUE_SOON_DAYS);
        return "catalog/policies";
    }

    @GetMapping("/policies/{id}")
    public String policy(@PathVariable Long id, Model model) {
        Policy policy = catalog.getOwnPolicy(id, currentUser.id());
        model.addAttribute("policy", policy);
        model.addAttribute("history", catalog.historyOf(policy.getId()));
        return "catalog/policy-detail";
    }
}
