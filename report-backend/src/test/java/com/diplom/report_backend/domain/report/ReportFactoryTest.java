package com.diplom.report_backend.domain.report;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.service.ReportFactory;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportFactoryTest {

    private final ReportFactory factory = new ReportFactory();

    @Test
    void createsDraftReportWithCreatedStatus() {
        Report report = factory.createDraft(
                "  Report A  ",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 30),
                " Analyst ",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID())
        );

        assertEquals(ReportStatus.CREATED, report.status());
        assertEquals("Report A", report.reportName());
        assertEquals("Analyst", report.createdByDisplayName());
    }

    @Test
    void failsForInvalidPeriod() {
        assertThrows(ReportDomainException.class, () -> factory.createDraft(
                "Report A",
                ReportOutputFormat.PDF,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 4, 1),
                "Analyst",
                List.of(UUID.randomUUID()),
                List.of(UUID.randomUUID())
        ));
    }
}
