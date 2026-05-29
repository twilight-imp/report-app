package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.application.report.ReportApplicationService;
import com.diplom.report_backend.application.report.dto.CreateReportCommand;
import com.diplom.report_backend.application.report.dto.ReportView;
import com.diplom.report_backend.application.schedule.port.ReportSchedulePersistencePort;
import com.diplom.report_backend.application.schedule.port.ReportScheduleTriggerPort;
import com.diplom.report_backend.domain.schedule.ReportSchedule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ReportScheduleExecutionService implements ReportScheduleTriggerPort {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduleExecutionService.class);

    private final ReportSchedulePersistencePort schedulePersistence;
    private final ReportApplicationService reportApplicationService;

    public ReportScheduleExecutionService(
            ReportSchedulePersistencePort schedulePersistence,
            ReportApplicationService reportApplicationService
    ) {
        this.schedulePersistence = schedulePersistence;
        this.reportApplicationService = reportApplicationService;
    }

    @Transactional
    public ReportView runNow(UUID scheduleId) {
        ReportSchedule schedule = schedulePersistence.getById(scheduleId);
        return execute(schedule);
    }

    @Override
    public void pollDueSchedules() {
        Instant now = Instant.now();
        List<UUID> dueIds = schedulePersistence.findDueIds(now);
        for (UUID scheduleId : dueIds) {
            try {
                runNow(scheduleId);
            } catch (RuntimeException exception) {
                log.error("Scheduled report run failed: scheduleId={}", scheduleId, exception);
            }
        }
    }

    private ReportView execute(ReportSchedule schedule) {
        schedule.ensureCanRun();
        java.time.LocalDate today = SchedulePeriodCalculator.today(SchedulePeriodCalculator.DEFAULT_ZONE);
        SchedulePeriodRange period = SchedulePeriodCalculator.resolvePreviousPeriod(schedule.frequency(), today);
        String reportName = schedule.name() + " — " + period.label();
        Instant now = Instant.now();
        CreateReportCommand command = new CreateReportCommand(
                schedule.createdByExternalId(),
                schedule.createdByDisplayName(),
                reportName,
                schedule.outputFormat(),
                period.from(),
                period.to(),
                schedule.datasetIds(),
                schedule.chartTemplateIds(),
                schedule.id()
        );
        ReportView created = reportApplicationService.create(command);
        ReportView running = reportApplicationService.run(created.id());

        Instant nextRun = SchedulePeriodCalculator.computeNextRunAfterExecution(
                schedule.frequency(),
                schedule.periodOffsetDays(),
                schedule.periodOffsetAnchor(),
                SchedulePeriodCalculator.DEFAULT_ZONE,
                period
        );
        schedulePersistence.updateRunTimestamps(schedule.id(), now, nextRun);
        log.info("Schedule executed: scheduleId={}, reportId={}, period={}..{}",
                schedule.id(), running.id(), period.from(), period.to()
        );
        return running;
    }
}


