package com.diplom.report_backend.application.report;

import com.diplom.report_backend.config.ReportObservability;
import com.diplom.report_backend.application.report.port.ReportPersistencePort;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReportStaleRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(ReportStaleRecoveryService.class);

    private final ReportPersistencePort reportPersistencePort;
    private final ReportStaleRecoverySettings settings;
    private final ReportObservability observability;

    public ReportStaleRecoveryService(
            ReportPersistencePort reportPersistencePort,
            ReportStaleRecoverySettings settings,
            ReportObservability observability
    ) {
        this.reportPersistencePort = reportPersistencePort;
        this.settings = settings;
        this.observability = observability;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void recoverStaleReportsOnStartup() {
        if (!settings.enabled()) {
            return;
        }
        int recovered = recoverStaleReports();
        if (recovered > 0) {
            log.info("Marked {} stale report(s) as FAILED on startup", recovered);
        }
    }

    @Transactional
    public int recoverStaleReports() {
        Instant now = Instant.now();
        List<Report> stale = new ArrayList<>();
        stale.addAll(reportPersistencePort.findStaleReports(
                ReportStatus.CREATED,
                now.minus(Duration.ofMinutes(settings.createdStaleMinutes()))
        ));
        stale.addAll(reportPersistencePort.findStaleInProgressReports(
                now.minus(Duration.ofMinutes(settings.inProgressStaleMinutes()))
        ));

        for (Report report : stale) {
            report.forceFail(now);
            reportPersistencePort.saveStatus(report);
            log.warn(
                    "Stale report marked FAILED: id={}, name={}",
                    report.id(),
                    report.reportName()
            );
        }
        int count = stale.size();
        observability.recordStaleRecovered(count);
        return count;
    }
}
