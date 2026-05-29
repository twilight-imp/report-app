package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.application.notification.NotificationKind;
import com.diplom.report_backend.application.notification.ReportOutcomeNotifier;
import com.diplom.report_backend.application.report.port.ReportFilePort;
import com.diplom.report_backend.application.report.port.ReportPersistencePort;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.model.TextDescription;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Component
public class ReportGenerationLifecycle {

    private final ReportPersistencePort reportPersistencePort;
    private final ReportOutcomeNotifier outcomeNotifier;

    public ReportGenerationLifecycle(
            ReportPersistencePort reportPersistencePort,
            ReportOutcomeNotifier outcomeNotifier
    ) {
        this.reportPersistencePort = reportPersistencePort;
        this.outcomeNotifier = outcomeNotifier;
    }

    @Transactional
    public Report begin(UUID reportId) {
        Report report = reportPersistencePort.getById(reportId);
        try {
            report.startGeneration(Instant.now());
        } catch (ReportDomainException exception) {
            throw new ValidationException(exception.getMessage());
        }
        reportPersistencePort.saveStatus(report);
        return report;
    }

    @Transactional
    public void complete(Report report, List<Chart> charts, List<TextDescription> descriptions, ReportFilePort.FileArtifact artifact) {
        try {
            report.completeGeneration(Instant.now(), artifact.fileName());
        } catch (ReportDomainException exception) {
            throw new ValidationException(exception.getMessage());
        }
        reportPersistencePort.saveGenerationResult(report, charts, descriptions, artifact);
        outcomeNotifier.onGenerationFinished(report, NotificationKind.REPORT_COMPLETED);
    }

    @Transactional
    public void fail(Report report) {
        try {
            report.failGeneration(Instant.now());
        } catch (ReportDomainException exception) {
            throw new ValidationException(exception.getMessage());
        }
        reportPersistencePort.saveStatus(report);
        outcomeNotifier.onGenerationFinished(report, NotificationKind.REPORT_FAILED);
    }
}
