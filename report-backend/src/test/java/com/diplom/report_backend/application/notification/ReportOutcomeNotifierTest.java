package com.diplom.report_backend.application.notification;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import com.diplom.report_backend.domain.report.model.Report;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportOutcomeNotifierTest {

    @Test
    void scheduledCompletedMessageIncludesScheduleName() {
        Report report = sampleReport(true, "Ежемесячный НИИАС");
        String message = ReportOutcomeNotifier.message(report, NotificationKind.REPORT_COMPLETED);
        assertTrue(message.contains("Ежемесячный НИИАС"));
        assertTrue(message.contains("готов"));
    }

    @Test
    void manualFailedMessageMentionsError() {
        Report report = sampleReport(false, null);
        String message = ReportOutcomeNotifier.message(report, NotificationKind.REPORT_FAILED);
        assertTrue(message.contains("ошибка"));
    }

    private static Report sampleReport(boolean scheduled, String scheduleName) {
        return new Report(
                UUID.randomUUID(),
                "Отчёт Q1",
                ReportOutputFormat.PDF,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 3, 31),
                "Аналитик",
                List.of(),
                List.of(),
                List.of(),
                false,
                ReportStatus.COMPLETED,
                Instant.parse("2025-04-01T08:00:00Z"),
                Instant.parse("2025-04-01T08:01:00Z"),
                Instant.parse("2025-04-01T08:05:00Z"),
                scheduled ? UUID.randomUUID() : null,
                scheduleName
        );
    }
}
