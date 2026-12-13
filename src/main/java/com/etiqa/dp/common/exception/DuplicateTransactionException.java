package com.etiqa.dp.common.exception;

/**
 * A wallet transaction with this reference already exists. Callers treat it as "already done".
 * WalletService is declared noRollbackFor this exception, so a caller may catch it
 * without the whole transaction becoming rollback-only.
 */
public class DuplicateTransactionException extends RuntimeException {
    public DuplicateTransactionException(String reference) {
        super("Transaction already recorded: " + reference);
    }
}
