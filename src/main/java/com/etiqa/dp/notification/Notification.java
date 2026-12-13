package com.etiqa.dp.notification;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR) @Column(nullable = false, length = 40) private NotificationType type;
    @Column(nullable = false, length = 120) private String title;
    @Column(nullable = false, length = 500) private String message;
    @Column(name = "link_url", length = 200) private String linkUrl;
    @Column(name = "is_read", nullable = false) private boolean read = false;
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;

    protected Notification() {}
    public Notification(Long userId, NotificationType type, String title, String message, String linkUrl) {
        this.userId = userId; this.type = type; this.title = title; this.message = message; this.linkUrl = linkUrl;
    }
    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getLinkUrl() { return linkUrl; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
