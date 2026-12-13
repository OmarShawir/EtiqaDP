package com.etiqa.dp.withdrawal.controller;

public class WithdrawalForm {
    private Long accountId;
    private String amount;

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
}