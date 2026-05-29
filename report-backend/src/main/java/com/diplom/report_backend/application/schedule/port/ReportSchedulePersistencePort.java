package com.diplom.report_backend.application.schedule.port;

import com.diplom.report_backend.application.schedule.dto.CreateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.dto.UpdateReportScheduleCommand;
import com.diplom.report_backend.domain.schedule.ReportSchedule;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReportSchedulePersistencePort {

    ReportSchedule create(CreateReportScheduleCommand command, Instant nextRunAt);

    ReportSchedule getByIdForOwner(UUID scheduleId, UUID ownerUserId);

    ReportScheduleListSlice findPage(UUID ownerUserId, boolean archived, int page, int size, boolean newestFirst);

    ReportSchedule update(UUID scheduleId, UUID ownerUserId, UpdateReportScheduleCommand command, Instant nextRunAt);

    ReportSchedule setArchived(UUID scheduleId, UUID ownerUserId, boolean archived);

    List<UUID> findDueIds(Instant now);

    ReportSchedule getById(UUID scheduleId);

    void updateRunTimestamps(UUID scheduleId, Instant lastRunAt, Instant nextRunAt);

    UUID resolveOwnerUserId(String externalId, String displayName);

    record ReportScheduleListSlice(
            List<ReportSchedule> content,
            long totalElements,
            int totalPages,
            int page,
            int size
    ) {
    }
}
