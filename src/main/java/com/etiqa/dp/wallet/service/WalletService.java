package com.etiqa.dp.wallet.service;

import com.etiqa.dp.wallet.model.TransactionType;
import com.etiqa.dp.wallet.model.WalletAccount;
import com.etiqa.dp.wallet.model.WalletTransaction;
import java.math.BigDecimal;

/**
 * THE shared money contract (owner: Najmeldeen, M5). Nobody else touches balances.
 * All methods JOIN the caller's transaction, so a failure anywhere rolls back everything.
 *
 * Reference convention: PAYOUT-{id}, WDR-{id}, WDR-{id}-REFUND, RNW-{id}, DON-{id}.
 * A repeated reference throws DuplicateTransactionException; the caller treats it as "already done".
 */
public interface WalletService {

    /** Creates the wallet (balance 0.00, ACTIVE) for a new customer. Called by registration. */
    WalletAccount createWallet(Long customerId);

    WalletTransaction credit(Long customerId, BigDecimal amount, TransactionType type,
                             String reference, String description);

    /** @throws com.etiqa.dp.common.exception.InsufficientFundsException when amount exceeds balance */
    WalletTransaction debit(Long customerId, BigDecimal amount, TransactionType type,
                            String reference, String description);

    /** Returns money for an earlier debit. Allowed once per refundReference; cannot exceed the original amount. */
    WalletTransaction refund(Long customerId, BigDecimal amount, String originalReference,
                             String refundReference, String description);

    BigDecimal getBalance(Long customerId);
}
