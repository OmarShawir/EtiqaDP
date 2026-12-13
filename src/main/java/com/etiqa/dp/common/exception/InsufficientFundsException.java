package com.etiqa.dp.common.exception;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class InsufficientFundsException extends BusinessRuleException {
    public InsufficientFundsException(BigDecimal balance) {
        super("Amount is higher than your balance (RM " + format(balance) + "). Enter a smaller amount.");
    }

    /** Same format as the money fragment: RM 1,234.50 (DESIGN.md A6). */
    private static String format(BigDecimal amount) {
        DecimalFormat f = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        return f.format(amount.setScale(2, RoundingMode.HALF_UP));
    }
}
