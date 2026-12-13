package com.etiqa.dp.wallet.repository;

import com.etiqa.dp.wallet.model.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    boolean existsByReference(String reference);
    Optional<WalletTransaction> findByReference(String reference);
    Page<WalletTransaction> findByWalletCustomerIdOrderByCreatedAtDescIdDesc(Long customerId, Pageable pageable);
}
