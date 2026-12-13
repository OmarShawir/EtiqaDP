package com.etiqa.dp.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Read and insert only: the application never updates or deletes audit rows (NFR-AUD-02). */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByActorIdOrderByCreatedAtDescIdDesc(Long actorId, Pageable pageable);

    List<AuditLog> findTop5ByOrderByCreatedAtDescIdDesc();

    Optional<AuditLog> findFirstByActorIdAndActionOrderByCreatedAtDesc(Long actorId, String action);

    @Query("select distinct a.action from AuditLog a order by a.action")
    List<String> findDistinctActions();

    /** PG-17 filters. userPattern matches the actor's name or email (lower case, with % wildcards). */
    @Query("""
           select a from AuditLog a
           where (:userPattern is null or a.actorId in
                    (select u.id from User u where lower(u.name) like :userPattern or lower(u.email) like :userPattern))
             and (:action is null or a.action = :action)
             and (:from is null or a.createdAt >= :from)
             and (:to is null or a.createdAt < :to)
           order by a.createdAt desc, a.id desc""")
    Page<AuditLog> search(@Param("userPattern") String userPattern, @Param("action") String action,
                          @Param("from") LocalDateTime from, @Param("to") LocalDateTime to, Pageable pageable);
}
