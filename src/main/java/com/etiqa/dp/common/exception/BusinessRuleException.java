package com.etiqa.dp.common.exception;

/** A business rule was broken (e.g. "you cannot approve your own payout"). Message is shown to the user. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) { super(message); }
}
