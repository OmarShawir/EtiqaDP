package com.etiqa.dp.audit;

import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Shared contract (owner: Omar, M1). Append-only: there is no update or delete. */
public interface AuditService {

    void log(Long actorId, String action, String entityType, Long entityId, String details);

    /** PG-13 My activity. */
    Page<AuditLog> activityOf(Long actorId, int page, int size);

    /** PG-17 Audit log. Every filter is optional (null or blank = all). */
    Page<AuditLog> search(String user, String action, LocalDate from, LocalDate to, int page, int size);

    /** PG-06 Latest audit entries. */
    List<AuditLog> latest();

    List<String> actions();

    Optional<LocalDateTime> lastLogin(Long userId);
}
