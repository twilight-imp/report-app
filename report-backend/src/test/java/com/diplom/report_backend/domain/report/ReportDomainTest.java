package com.diplom.report_backend.domain.report;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportDomainTest {

    @Test
    void validatesCreationRules() {
        assertThrows(ReportDomainException.class, () -> new Report(
                UUID.randomUUID(),
                "test",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 4, 1),
                "Analyst",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID()),
                List.of(),
                ReportStatus.CREATED,
                Instant.parse("2026-05-01T10:00:00Z"),
                null,
                null
        ));
    }

    @Test
    void allowsValidStateTransitions() {
        Report report = new Report(
                UUID.randomUUID(),
                "test",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 5, 1),
                "Analyst",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID()),
                List.of(),
                ReportStatus.CREATED,
                Instant.parse("2026-05-01T10:00:00Z"),
                null,
                null
        );

        report.validateForCreation();
        report.startGeneration(Instant.now());
        report.completeGeneration(Instant.now(), "result.pdf");

        assertEquals(ReportStatus.COMPLETED, report.status());
        assertEquals(1, report.fileNames().size());
    }

    @Test
    void rejectsInvalidTransitions() {
        Report report = new Report(
                UUID.randomUUID(),
                "test",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 5, 1),
                "Analyst",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID()),
                List.of(),
                ReportStatus.CREATED,
                Instant.parse("2026-05-01T10:00:00Z"),
                null,
                null
        );

        assertThrows(ReportDomainException.class, () -> report.completeGeneration(Instant.now(), "result.pdf"));
    }

    @Test
    void forceFailFromCreated() {
        Report report = createdReport();
        report.forceFail(Instant.now());
        assertEquals(ReportStatus.FAILED, report.status());
    }

    @Test
    void canRetryAfterFailed() {
        Report report = createdReport();
        report.startGeneration(Instant.now());
        report.failGeneration(Instant.now());
        report.startGeneration(Instant.now());
        assertEquals(ReportStatus.IN_PROGRESS, report.status());
    }

    private static Report createdReport() {
        return new Report(
                UUID.randomUUID(),
                "test",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 5, 1),
                "Analyst",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID()),
                List.of(),
                ReportStatus.CREATED,
                Instant.parse("2026-05-01T10:00:00Z"),
                null,
                null
        );
    }
}
