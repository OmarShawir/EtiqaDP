package com.etiqa.dp.donation.controller;

/** Amount typed on PG-83. Kept as text so the user's input stays after an error. */
public class DonationForm {

    private String amount;

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
}
