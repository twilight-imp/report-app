package com.diplom.report_backend.application.notification;

import com.diplom.report_backend.application.notification.dto.CreateNotificationCommand;
import com.diplom.report_backend.application.notification.port.NotificationPort;
import com.diplom.report_backend.application.report.port.ReportPersistencePort;
import com.diplom.report_backend.domain.report.model.Report;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class ReportOutcomeNotifier {

    private static final Logger log = LoggerFactory.getLogger(ReportOutcomeNotifier.class);
    private static final DateTimeFormatter PERIOD = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final NotificationPort notificationPort;
    private final ReportPersistencePort reportPersistencePort;

    public ReportOutcomeNotifier(NotificationPort notificationPort, ReportPersistencePort reportPersistencePort) {
        this.notificationPort = notificationPort;
        this.reportPersistencePort = reportPersistencePort;
    }

    public void onGenerationFinished(Report report, NotificationKind kind) {
        try {
            UUID ownerUserId = reportPersistencePort.findOwnerUserId(report.id()).orElse(null);
            if (ownerUserId == null) {
                log.warn("Skip notification: report owner not found, reportId={}", report.id());
                return;
            }
            notificationPort.create(new CreateNotificationCommand(
                    ownerUserId,
                    report.id(),
                    kind,
                    title(report, kind),
                    message(report, kind)
            ));
        } catch (Exception exception) {
            log.warn("Failed to create notification for reportId={}, kind={}", report.id(), kind, exception);
        }
    }

    static String title(Report report, NotificationKind kind) {
        if (kind == NotificationKind.REPORT_COMPLETED) {
            return report.scheduled() ? "Периодический отчёт готов" : "Отчёт готов";
        }
        return report.scheduled() ? "Ошибка периодического отчёта" : "Ошибка формирования отчёта";
    }

    static String message(Report report, NotificationKind kind) {
        String period = PERIOD.format(report.periodFrom()) + "–" + PERIOD.format(report.periodTo());
        if (report.scheduled()) {
            String schedule = report.scheduleName() != null && !report.scheduleName().isBlank()
                    ? report.scheduleName()
                    : "шаблон";
            if (kind == NotificationKind.REPORT_COMPLETED) {
                return "Шаблон «" + schedule + "»: отчет «" + report.reportName() + "» за период "
                        + period + " готов.";
            }
            return "Шаблон «" + schedule + "»: не удалось сформировать отчет «" + report.reportName()
                    + "» за период " + period + ".";
        }
        if (kind == NotificationKind.REPORT_COMPLETED) {
            return "Отчет «" + report.reportName() + "» за период " + period + " готов.";
        }
        return "Отчет «" + report.reportName() + "» за период " + period + ": ошибка формирования.";
    }
}
