package com.diplom.report_backend.domain.schedule;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportScheduleTest {

    @Test
    void ensureCanRun_rejectsArchived() {
        ReportSchedule schedule = sample(true, true);
        assertThrows(IllegalStateException.class, schedule::ensureCanRun);
    }

    @Test
    void canRun_whenActive() {
        ReportSchedule schedule = sample(true, false);
        assertTrue(schedule.canRun());
    }

    private static ReportSchedule sample(boolean enabled, boolean archived) {
        return new ReportSchedule(
                UUID.randomUUID(),
                "Test",
                enabled,
                archived,
                ScheduleFrequency.MONTHLY,
                1,
                PeriodOffsetAnchor.AFTER_PERIOD_END,
                ReportOutputFormat.PDF,
                UUID.randomUUID(),
                "ext",
                "User",
                List.of(UUID.randomUUID()),
                List.of("ds"),
                List.of(UUID.randomUUID()),
                List.of("chart"),
                null,
                Instant.parse("2026-05-01T09:00:00Z"),
                Instant.EPOCH,
                Instant.EPOCH
        );
    }
}
