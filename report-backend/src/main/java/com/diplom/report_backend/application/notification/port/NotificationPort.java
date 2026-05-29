package com.diplom.report_backend.application.notification.port;

import com.diplom.report_backend.application.notification.dto.CreateNotificationCommand;
import com.diplom.report_backend.application.notification.dto.NotificationView;

import java.util.List;
import java.util.UUID;

public interface NotificationPort {

    void create(CreateNotificationCommand command);

    List<NotificationView> findUnreadForUser(UUID userId, int limit);

    long countUnread(UUID userId);

    boolean markRead(UUID notificationId, UUID userId);

    int markAllRead(UUID userId);
}
