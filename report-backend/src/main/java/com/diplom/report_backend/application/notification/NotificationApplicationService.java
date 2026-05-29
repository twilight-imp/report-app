package com.diplom.report_backend.application.notification;

import com.diplom.report_backend.application.notification.dto.NotificationView;
import com.diplom.report_backend.application.notification.port.NotificationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationApplicationService {

    private final NotificationPort notificationPort;

    public NotificationApplicationService(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @Transactional(readOnly = true)
    public List<NotificationView> findUnread(UUID userId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return notificationPort.findUnreadForUser(userId, safeLimit);
    }

    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return notificationPort.countUnread(userId);
    }

    @Transactional
    public boolean markRead(UUID userId, UUID notificationId) {
        return notificationPort.markRead(notificationId, userId);
    }

    @Transactional
    public int markAllRead(UUID userId) {
        return notificationPort.markAllRead(userId);
    }
}
