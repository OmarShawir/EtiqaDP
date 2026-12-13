package com.etiqa.dp.wallet;

import com.etiqa.dp.common.exception.BusinessRuleException;
import com.etiqa.dp.common.exception.DuplicateTransactionException;
import com.etiqa.dp.common.exception.InsufficientFundsException;
import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import com.etiqa.dp.user.service.UserService;
import com.etiqa.dp.wallet.model.TransactionType;
import com.etiqa.dp.wallet.model.WalletAccount;
import com.etiqa.dp.wallet.model.WalletStatus;
import com.etiqa.dp.wallet.repository.WalletAccountRepository;
import com.etiqa.dp.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The mandatory money tests (architecture.md section 10). Real database transactions, no mocks.
 * Each test makes its own customer with unique references, so tests do not affect each other.
 */
@SpringBootTest
@ActiveProfiles("test")
class WalletServiceTest {

    @Autowired WalletService wallets;
    @Autowired UserService users;
    @Autowired WalletAccountRepository walletRepo;

    private Long newCustomer() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        User u = users.create("Test " + id, id + "@etiqadp.test", "0123456789", "Etiqa@2026", Role.CUSTOMER);
        wallets.createWallet(u.getId());
        return u.getId();
    }

    private static String ref(String prefix) { return prefix + "-" + UUID.randomUUID(); }
    private static BigDecimal rm(String v) { return new BigDecimal(v); }

    @Test
    void creditIncreasesBalanceAndStoresBalanceAfter() {
        Long c = newCustomer();
        var tx = wallets.credit(c, rm("200.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("200.00");
        assertThat(tx.getBalanceAfter()).isEqualByComparingTo("200.00");
    }

    @Test
    void debitMoreThanBalanceIsRejectedAndBalanceUnchanged() {
        Long c = newCustomer();
        wallets.credit(c, rm("100.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");
        assertThatThrownBy(() -> wallets.debit(c, rm("100.01"), TransactionType.WITHDRAWAL_DEBIT, ref("WDR"), "test"))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("100.00");
    }

    @Test
    void sameReferenceCannotPostTwice() {
        Long c = newCustomer();
        String reference = ref("PAYOUT");
        wallets.credit(c, rm("50.00"), TransactionType.PAYOUT_CREDIT, reference, "first");
        assertThatThrownBy(() -> wallets.credit(c, rm("50.00"), TransactionType.PAYOUT_CREDIT, reference, "again"))
                .isInstanceOf(DuplicateTransactionException.class);
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("50.00");
    }

    @Test
    void failedWithdrawalIsRefundedExactlyOnce() {
        Long c = newCustomer();
        wallets.credit(c, rm("300.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");
        String wdr = ref("WDR");
        wallets.debit(c, rm("200.00"), TransactionType.WITHDRAWAL_DEBIT, wdr, "withdraw");
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("100.00");

        String refundRef = wdr + "-REFUND";
        wallets.refund(c, rm("200.00"), wdr, refundRef, "bank failed");
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("300.00");

        assertThatThrownBy(() -> wallets.refund(c, rm("200.00"), wdr, refundRef, "bank failed again"))
                .isInstanceOf(DuplicateTransactionException.class);
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("300.00");
    }

    @Test
    void refundCannotExceedOriginalAmount() {
        Long c = newCustomer();
        wallets.credit(c, rm("300.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");
        String wdr = ref("WDR");
        wallets.debit(c, rm("100.00"), TransactionType.WITHDRAWAL_DEBIT, wdr, "withdraw");
        assertThatThrownBy(() -> wallets.refund(c, rm("150.00"), wdr, wdr + "-REFUND", "too much"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void amountsMustBePositiveWithTwoDecimals() {
        Long c = newCustomer();
        assertThatThrownBy(() -> wallets.credit(c, rm("0"), TransactionType.PAYOUT_CREDIT, ref("P"), "x"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> wallets.credit(c, rm("-5.00"), TransactionType.PAYOUT_CREDIT, ref("P"), "x"))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> wallets.credit(c, rm("1.234"), TransactionType.PAYOUT_CREDIT, ref("P"), "x"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void suspendedWalletCannotBeDebited() {
        Long c = newCustomer();
        wallets.credit(c, rm("100.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");
        WalletAccount w = walletRepo.findByCustomerId(c).orElseThrow();
        w.setStatus(WalletStatus.SUSPENDED);
        walletRepo.save(w);
        assertThatThrownBy(() -> wallets.debit(c, rm("10.00"), TransactionType.DONATION_DEBIT, ref("DON"), "x"))
                .isInstanceOf(BusinessRuleException.class);
    }

    /** 10 parallel withdrawals of RM 30 from RM 100: exactly 3 may succeed, balance ends at RM 10. */
    @Test
    void parallelDebitsCanNeverOverspend() throws Exception {
        Long c = newCustomer();
        wallets.credit(c, rm("100.00"), TransactionType.PAYOUT_CREDIT, ref("PAYOUT"), "test");

        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                try {
                    start.await();
                    wallets.debit(c, rm("30.00"), TransactionType.WITHDRAWAL_DEBIT, ref("WDR"), "parallel");
                    ok.incrementAndGet();
                } catch (InsufficientFundsException e) {
                    rejected.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        start.countDown();
        for (Future<?> f : futures) f.get(30, TimeUnit.SECONDS);
        pool.shutdown();

        assertThat(ok.get()).isEqualTo(3);
        assertThat(rejected.get()).isEqualTo(7);
        assertThat(wallets.getBalance(c)).isEqualByComparingTo("10.00");
    }
}
