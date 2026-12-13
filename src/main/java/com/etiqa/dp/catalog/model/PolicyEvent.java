package com.etiqa.dp.catalog.model;

public enum PolicyEvent {
    PURCHASED("Purchased"), RENEWED("Renewed");

    private final String label;
    PolicyEvent(String label) { this.label = label; }
    public String getLabel() { return label; }
}
