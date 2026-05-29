package com.diplom.report_backend.application.notification.dto;

import com.diplom.report_backend.application.notification.NotificationKind;

import java.time.Instant;
import java.util.UUID;

public record NotificationView(
        UUID id,
        UUID reportId,
        NotificationKind kind,
        String title,
        String message,
        boolean read,
        Instant createdAt
) {
}
