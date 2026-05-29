package com.diplom.report_backend.application.notification.dto;

import com.diplom.report_backend.application.notification.NotificationKind;

import java.util.UUID;

public record CreateNotificationCommand(
        UUID userId,
        UUID reportId,
        NotificationKind kind,
        String title,
        String message
) {
}
