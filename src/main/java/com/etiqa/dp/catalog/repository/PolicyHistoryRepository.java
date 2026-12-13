package com.etiqa.dp.catalog.repository;

import com.etiqa.dp.catalog.model.PolicyHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PolicyHistoryRepository extends JpaRepository<PolicyHistory, Long> {
    List<PolicyHistory> findByPolicyIdOrderByEventDateDesc(Long policyId);
}
