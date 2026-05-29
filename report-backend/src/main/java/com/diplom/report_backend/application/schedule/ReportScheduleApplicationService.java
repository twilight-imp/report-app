package com.diplom.report_backend.application.schedule;

import com.diplom.report_backend.application.report.ReportApplicationService;
import com.diplom.report_backend.application.report.dto.PagedReportViews;
import com.diplom.report_backend.application.schedule.dto.CreateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.dto.PagedReportScheduleViews;
import com.diplom.report_backend.application.schedule.dto.ReportScheduleView;
import com.diplom.report_backend.application.schedule.dto.UpdateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.port.ReportSchedulePersistencePort;
import com.diplom.report_backend.config.ReportScheduleProperties;
import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ReportSchedule;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReportScheduleApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduleApplicationService.class);

    private final ReportSchedulePersistencePort schedulePersistence;
    private final ReportScheduleExecutionService executionService;
    private final ReportApplicationService reportApplicationService;
    private final ReportScheduleProperties scheduleProperties;

    public ReportScheduleApplicationService(
            ReportSchedulePersistencePort schedulePersistence,
            ReportScheduleExecutionService executionService,
            ReportApplicationService reportApplicationService,
            ReportScheduleProperties scheduleProperties
    ) {
        this.schedulePersistence = schedulePersistence;
        this.executionService = executionService;
        this.reportApplicationService = reportApplicationService;
        this.scheduleProperties = scheduleProperties;
    }

    @Transactional
    public ReportScheduleView create(CreateReportScheduleCommand command) {
        Instant nextRun = SchedulePeriodCalculator.computeNextRunAt(
                command.frequency(),
                command.periodOffsetDays(),
                command.periodOffsetAnchor(),
                SchedulePeriodCalculator.DEFAULT_ZONE,
                SchedulePeriodCalculator.today(SchedulePeriodCalculator.DEFAULT_ZONE)
        );
        ReportSchedule created = schedulePersistence.create(command, nextRun);
        scheduleInitialRunAfterCommit(created.id());
        return ReportScheduleViews.toView(created);
    }

    private void scheduleInitialRunAfterCommit(UUID scheduleId) {
        if (!scheduleProperties.isRunInitialOnCreate()) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            runInitialReportQuietly(scheduleId);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                runInitialReportQuietly(scheduleId);
            }
        });
    }

    private void runInitialReportQuietly(UUID scheduleId) {
        try {
            executionService.runNow(scheduleId);
            log.info("Initial scheduled report started for new scheduleId={}", scheduleId);
        } catch (RuntimeException exception) {
            log.error("Initial scheduled report failed for scheduleId={}", scheduleId, exception);
        }
    }

    @Transactional(readOnly = true)
    public PagedReportScheduleViews findPage(
            UUID ownerUserId,
            String scope,
            int page,
            int size,
            boolean newestFirst
    ) {
        boolean archived = "archived".equalsIgnoreCase(scope == null ? "" : scope.trim());
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        ReportSchedulePersistencePort.ReportScheduleListSlice slice = schedulePersistence.findPage(
                ownerUserId,
                archived,
                safePage,
                safeSize,
                newestFirst
        );
        return new PagedReportScheduleViews(
                slice.content().stream().map(ReportScheduleViews::toView).toList(),
                slice.totalElements(),
                slice.totalPages(),
                slice.page(),
                slice.size()
        );
    }

    @Transactional(readOnly = true)
    public ReportScheduleView getById(UUID scheduleId, UUID ownerUserId) {
        return ReportScheduleViews.toView(schedulePersistence.getByIdForOwner(scheduleId, ownerUserId));
    }

    @Transactional
    public ReportScheduleView update(UUID scheduleId, UUID ownerUserId, UpdateReportScheduleCommand command) {
        ReportSchedule current = schedulePersistence.getByIdForOwner(scheduleId, ownerUserId);
        ScheduleFrequency frequency = command.frequency() != null ? command.frequency() : current.frequency();
        PeriodOffsetAnchor anchor = command.periodOffsetAnchor() != null
                ? command.periodOffsetAnchor()
                : current.periodOffsetAnchor();
        int offsetDays = command.periodOffsetDays() != null ? command.periodOffsetDays() : current.periodOffsetDays();
        Instant nextRun = SchedulePeriodCalculator.computeNextRunAt(
                frequency,
                offsetDays,
                anchor,
                SchedulePeriodCalculator.DEFAULT_ZONE,
                SchedulePeriodCalculator.today(SchedulePeriodCalculator.DEFAULT_ZONE)
        );
        return ReportScheduleViews.toView(schedulePersistence.update(scheduleId, ownerUserId, command, nextRun));
    }

    @Transactional
    public ReportScheduleView archive(UUID scheduleId, UUID ownerUserId) {
        return ReportScheduleViews.toView(schedulePersistence.setArchived(scheduleId, ownerUserId, true));
    }

    @Transactional
    public ReportScheduleView restore(UUID scheduleId, UUID ownerUserId) {
        return ReportScheduleViews.toView(schedulePersistence.setArchived(scheduleId, ownerUserId, false));
    }

    @Transactional(readOnly = true)
    public PagedReportViews findScheduleReports(UUID scheduleId, UUID ownerUserId, int page, int size, boolean newestFirst) {
        schedulePersistence.getByIdForOwner(scheduleId, ownerUserId);
        return reportApplicationService.findReportsPage("active", page, size, newestFirst, scheduleId, null);
    }

    public com.diplom.report_backend.application.report.dto.ReportView runNow(UUID scheduleId) {
        return executionService.runNow(scheduleId);
    }
}
