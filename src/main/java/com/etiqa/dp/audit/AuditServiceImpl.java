package com.etiqa.dp.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> activityOf(Long actorId, int page, int size) {
        return repository.findByActorIdOrderByCreatedAtDescIdDesc(actorId, PageRequest.of(Math.max(page, 0), size));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> search(String user, String action, LocalDate from, LocalDate to, int page, int size) {
        String userPattern = (user == null || user.isBlank()) ? null : "%" + user.trim().toLowerCase() + "%";
        String act = (action == null || action.isBlank()) ? null : action;
        return repository.search(userPattern, act,
                from == null ? null : from.atStartOfDay(),
                to == null ? null : to.plusDays(1).atStartOfDay(),     // "to" date is inclusive
                PageRequest.of(Math.max(page, 0), size));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> latest() { return repository.findTop5ByOrderByCreatedAtDescIdDesc(); }

    @Override
    @Transactional(readOnly = true)
    public List<String> actions() { return repository.findDistinctActions(); }

    @Override
    @Transactional(readOnly = true)
    public Optional<LocalDateTime> lastLogin(Long userId) {
        return repository.findFirstByActorIdAndActionOrderByCreatedAtDesc(userId, "LOGGED_IN").map(AuditLog::getCreatedAt);
    }
}
