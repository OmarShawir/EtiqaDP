package com.etiqa.dp.wallet.service;

import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.exception.DuplicateTransactionException;
import com.etiqa.dp.common.exception.InsufficientFundsException;
import com.etiqa.dp.common.exception.NotFoundException;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.repository.UserRepository;
import com.etiqa.dp.wallet.model.*;
import com.etiqa.dp.wallet.repository.WalletAccountRepository;
import com.etiqa.dp.wallet.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Rules implemented here:
 *  - amount must be positive with at most 2 decimals
 *  - the wallet row is locked (pessimistic write) before the balance is read
 *  - a suspended wallet cannot be debited (credits are still allowed, e.g. an approved payout)
 *  - reference is unique -> the same operation can never post twice
 *  - balanceAfter is stored on every row, balance changes in the same transaction
 *
 * noRollbackFor Duplicate...: the caller may catch it ("already done") and carry on.
 */
@Service
public class WalletServiceImpl implements WalletService {

    private final WalletAccountRepository wallets;
    private final WalletTransactionRepository transactions;
    private final UserRepository users;

    public WalletServiceImpl(WalletAccountRepository wallets, WalletTransactionRepository transactions,
                             UserRepository users) {
        this.wallets = wallets; this.transactions = transactions; this.users = users;
    }

    @Override
    @Transactional
    public WalletAccount createWallet(Long customerId) {
        return wallets.findByCustomerId(customerId).orElseGet(() -> {
            User customer = users.findById(customerId)
                    .orElseThrow(() -> new NotFoundException("Customer not found."));
            return wallets.save(new WalletAccount(customer));
        });
    }

    @Override
    @Transactional(noRollbackFor = DuplicateTransactionException.class)
    public WalletTransaction credit(Long customerId, BigDecimal amount, TransactionType type,
                                    String reference, String description) {
        return post(customerId, amount, Direction.CREDIT, type, reference, description);
    }

    @Override
    @Transactional(noRollbackFor = DuplicateTransactionException.class)
    public WalletTransaction debit(Long customerId, BigDecimal amount, TransactionType type,
                                   String reference, String description) {
        return post(customerId, amount, Direction.DEBIT, type, reference, description);
    }

    @Override
    @Transactional(noRollbackFor = DuplicateTransactionException.class)
    public WalletTransaction refund(Long customerId, BigDecimal amount, String originalReference,
                                    String refundReference, String description) {
        WalletTransaction original = transactions.findByReference(originalReference)
                .orElseThrow(() -> new BusinessRuleException("Original transaction not found."));
        if (original.getDirection() != Direction.DEBIT
                || !original.getWallet().getCustomer().getId().equals(customerId)) {
            throw new BusinessRuleException("Only your own debits can be refunded.");
        }
        if (amount == null || amount.compareTo(original.getAmount()) > 0) {
            throw new BusinessRuleException("Refund cannot be more than the original amount.");
        }
        return post(customerId, amount, Direction.CREDIT, TransactionType.WITHDRAWAL_REFUND,
                refundReference, description);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long customerId) {
        return wallets.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Wallet not found."))
                .getBalance();
    }

    private WalletTransaction post(Long customerId, BigDecimal amount, Direction direction,
                                   TransactionType type, String reference, String description) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            throw new BusinessRuleException("Amount must be greater than zero with at most 2 decimals.");
        }
        if (reference == null || reference.isBlank()) {
            throw new BusinessRuleException("A transaction reference is required.");
        }
        WalletAccount wallet = wallets.findByCustomerIdForUpdate(customerId)
                .orElseThrow(() -> new NotFoundException("Wallet not found."));

        // Checked AFTER the lock so two parallel calls cannot both pass.
        if (transactions.existsByReference(reference)) {
            throw new DuplicateTransactionException(reference);
        }

        BigDecimal newBalance;
        if (direction == Direction.DEBIT) {
            if (wallet.getStatus() == WalletStatus.SUSPENDED) {
                throw new BusinessRuleException("Your wallet is suspended. You can view it but not move money.");
            }
            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException(wallet.getBalance());
            }
            newBalance = wallet.getBalance().subtract(amount);
        } else {
            newBalance = wallet.getBalance().add(amount);
        }
        wallet.setBalance(newBalance);
        wallets.save(wallet);
        return transactions.save(new WalletTransaction(wallet, direction, type,
                amount.setScale(2), newBalance, reference, description));
    }
}
