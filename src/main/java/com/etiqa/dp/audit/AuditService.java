package com.etiqa.dp.audit;

/** Shared contract (owner: Omar, M1). Append-only: there is no update or delete. */
public interface AuditService {
    void log(Long actorId, String action, String entityType, Long entityId, String details);
}
