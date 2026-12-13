package com.etiqa.dp.catalog.model;

public enum ProductType {
    INSURANCE("Insurance"), TAKAFUL("Takaful");

    private final String label;
    ProductType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
