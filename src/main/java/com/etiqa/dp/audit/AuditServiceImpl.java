package com.etiqa.dp.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository repository;

    public AuditServiceImpl(AuditLogRepository repository) { this.repository = repository; }

    /** Joins the caller's transaction: if the business action rolls back, so does its audit row. */
    @Override
    @Transactional
    public void log(Long actorId, String action, String entityType, Long entityId, String details) {
        repository.save(new AuditLog(actorId, action, entityType, entityId, details));
    }
}
