package com.etiqa.dp.wallet.repository;

import com.etiqa.dp.wallet.model.WalletAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface WalletAccountRepository extends JpaRepository<WalletAccount, Long> {

    Optional<WalletAccount> findByCustomerId(Long customerId);

    /** Row lock: concurrent debits on the same wallet run one after another. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WalletAccount w where w.customer.id = :customerId")
    Optional<WalletAccount> findByCustomerIdForUpdate(@Param("customerId") Long customerId);
}
