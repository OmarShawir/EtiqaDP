package com.etiqa.dp.catalog.dto;

import com.etiqa.dp.catalog.model.Product;
import com.etiqa.dp.catalog.model.ProductType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/** Add / edit product (PG-25, PG-26). */
public class ProductForm {

    @NotBlank(message = "Enter a product name.")
    @Size(max = 100, message = "Name is too long (100 characters at most).")
    private String name;

    @NotNull(message = "Choose a type.")
    private ProductType type;

    @Size(max = 500, message = "Description is too long (500 characters at most).")
    private String description;

    @NotNull(message = "Enter the yearly premium.")
    @DecimalMin(value = "0.01", message = "Premium must be greater than zero.")
    @DecimalMax(value = "100000.00", message = "Premium cannot be more than RM 100,000.00.")
    @Digits(integer = 6, fraction = 2, message = "Use at most 2 decimals, e.g. 120.50.")
    private BigDecimal premium;

    @NotNull(message = "Enter the term in months.")
    @Min(value = 1, message = "Term must be at least 1 month.")
    @Max(value = 120, message = "Term cannot be more than 120 months.")
    private Integer termMonths = 12;

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.name = p.getName(); f.type = p.getType(); f.description = p.getDescription();
        f.premium = p.getPremium(); f.termMonths = p.getTermMonths();
        return f;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ProductType getType() { return type; }
    public void setType(ProductType type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPremium() { return premium; }
    public void setPremium(BigDecimal premium) { this.premium = premium; }
    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
}
