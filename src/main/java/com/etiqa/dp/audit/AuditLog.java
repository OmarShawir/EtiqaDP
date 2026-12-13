package com.etiqa.dp.audit;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "actor_id") private Long actorId;
    @Column(nullable = false, length = 80) private String action;
    @Column(name = "entity_type", length = 60) private String entityType;
    @Column(name = "entity_id") private Long entityId;
    @Column(length = 500) private String details;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;

    protected AuditLog() {}
    public AuditLog(Long actorId, String action, String entityType, Long entityId, String details) {
        this.actorId = actorId; this.action = action; this.entityType = entityType;
        this.entityId = entityId; this.details = details;
    }
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getActorId() { return actorId; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public Long getEntityId() { return entityId; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
