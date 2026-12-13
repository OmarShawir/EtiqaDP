package com.etiqa.dp.wallet.model;

/** OPENING_BALANCE is for seed data only, so reconciliation never mistakes it for a payout credit. */
public enum TransactionType {
    PAYOUT_CREDIT, WITHDRAWAL_DEBIT, WITHDRAWAL_REFUND, REINVESTMENT_DEBIT, DONATION_DEBIT, OPENING_BALANCE
}
