package com.etiqa.dp.withdrawal.controller;

public class BankAccountForm {
    private Long editId;
    private String bank;
    private String holderName;
    private String accountNumber;

    public Long getEditId() { return editId; }
    public void setEditId(Long editId) { this.editId = editId; }
    public String getBank() { return bank; }
    public void setBank(String bank) { this.bank = bank; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
}