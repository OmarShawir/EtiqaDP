package com.etiqa.dp.notification;

/** Shared contract (owner: Hosam, M8). Simple version provided by the Team Leader; Hosam extends it. */
public interface NotificationService {
    void notify(Long userId, NotificationType type, String title, String message, String linkUrl);
    long unreadCount(Long userId);
}
