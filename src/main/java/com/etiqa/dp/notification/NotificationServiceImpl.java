package com.etiqa.dp.notification;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    public NotificationServiceImpl(NotificationRepository repository) { this.repository = repository; }

    @Override
    @Transactional
    public void notify(Long userId, NotificationType type, String title, String message, String linkUrl) {
        repository.save(new Notification(userId, type, title, message, linkUrl));
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return repository.countByUserIdAndReadFalse(userId);
    }
}
