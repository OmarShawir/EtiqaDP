package com.etiqa.dp.user.repository;

import com.etiqa.dp.user.model.Role;
import com.etiqa.dp.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countByRole(Role role);
    long countByActiveTrue();

    /** PG-14 filters: pattern matches name or email (lower case, with % wildcards). */
    @Query("""
           select u from User u
           where (:pattern is null or lower(u.name) like :pattern or lower(u.email) like :pattern)
             and (:role is null or u.role = :role)
             and (:active is null or u.active = :active)
           order by u.createdAt desc, u.id desc""")
    Page<User> search(@Param("pattern") String pattern, @Param("role") Role role,
                      @Param("active") Boolean active, Pageable pageable);
}
