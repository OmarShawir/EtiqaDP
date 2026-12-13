package com.etiqa.dp.catalog.repository;

import com.etiqa.dp.catalog.model.Policy;
import com.etiqa.dp.catalog.model.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

/** Queries fetch the product with the policy, because views render after the transaction ends (open-in-view=false). */
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    @Query("select p from Policy p join fetch p.product where p.customer.id = :customerId order by p.renewalDate")
    List<Policy> findByCustomer(@Param("customerId") Long customerId);

    @Query("select p from Policy p join fetch p.product where p.customer.id = :customerId and p.status = :status order by p.renewalDate")
    List<Policy> findByCustomerAndStatus(@Param("customerId") Long customerId, @Param("status") PolicyStatus status);

    @Query("select p from Policy p join fetch p.product where p.id = :id and p.customer.id = :customerId")
    Optional<Policy> findOwned(@Param("id") Long id, @Param("customerId") Long customerId);

    boolean existsByProductId(Long productId);

    long countByStatus(PolicyStatus status);
}
