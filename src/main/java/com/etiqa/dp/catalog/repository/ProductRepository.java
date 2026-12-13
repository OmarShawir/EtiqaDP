package com.etiqa.dp.catalog.repository;

import com.etiqa.dp.catalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrueOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    long countByActiveTrue();

    /** Admin list (PG-24): optional name search and active filter. */
    @Query("""
           select p from Product p
           where (:q is null or lower(p.name) like :q)
             and (:active is null or p.active = :active)
           order by p.name""")
    List<Product> search(@Param("q") String q, @Param("active") Boolean active);
}
