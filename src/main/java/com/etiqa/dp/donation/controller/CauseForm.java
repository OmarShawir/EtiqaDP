package com.etiqa.dp.donation.controller;

/** Form data of PG-81 (add or edit a cause). */
public class CauseForm {

    private String name;
    private String description;
    private boolean active = true;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
