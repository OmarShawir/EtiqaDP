package com.etiqa.dp.catalog.controller;

import com.etiqa.dp.catalog.dto.ProductForm;
import com.etiqa.dp.catalog.model.Product;
import com.etiqa.dp.catalog.model.ProductType;
import com.etiqa.dp.catalog.service.CatalogService;
import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** PG-24 Manage products, PG-25 Add product, PG-26 Edit product. No delete: deactivate instead. */
@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final CatalogService catalog;
    private final CurrentUser currentUser;

    public AdminProductController(CatalogService catalog, CurrentUser currentUser) {
        this.catalog = catalog; this.currentUser = currentUser;
    }

    @ModelAttribute("productTypes")
    public ProductType[] productTypes() { return ProductType.values(); }

    @GetMapping
    public String list(@RequestParam(required = false) String q, @RequestParam(required = false) String status, Model model) {
        model.addAttribute("products", catalog.searchProducts(q, status));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("status", status == null ? "" : status);
        return "catalog/admin-products";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new ProductForm());
        return "catalog/admin-product-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") ProductForm form, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "catalog/admin-product-form";
        try {
            Product p = catalog.createProduct(form, currentUser.id());
            ra.addFlashAttribute("success", "Product \"" + p.getName() + "\" saved.");
        } catch (BusinessRuleException ex) {
            result.rejectValue("name", "duplicate", ex.getMessage());
            return "catalog/admin-product-form";
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product p = catalog.getProduct(id);
        model.addAttribute("form", ProductForm.from(p));
        addProduct(model, p);
        return "catalog/admin-product-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        Product p = catalog.getProduct(id);
        if (!result.hasErrors()) {
            try {
                catalog.updateProduct(id, form, currentUser.id());
                ra.addFlashAttribute("success", "Product updated.");
                return "redirect:/admin/products/" + id + "/edit";
            } catch (BusinessRuleException ex) {
                result.rejectValue("name", "duplicate", ex.getMessage());
            }
        }
        addProduct(model, p);
        return "catalog/admin-product-form";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes ra) {
        catalog.setProductActive(id, false, currentUser.id());
        ra.addFlashAttribute("success", "Product deactivated. Customers no longer see it.");
        return "redirect:/admin/products/" + id + "/edit";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id, RedirectAttributes ra) {
        catalog.setProductActive(id, true, currentUser.id());
        ra.addFlashAttribute("success", "Product activated. Customers can see it again.");
        return "redirect:/admin/products/" + id + "/edit";
    }

    private void addProduct(Model model, Product p) {
        model.addAttribute("product", p);
        model.addAttribute("inUse", catalog.isProductInUse(p.getId()));
    }
}
