package com.diplom.report_backend.adapters.inbound.rest.schedule.dto;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;

import java.util.List;
import java.util.UUID;

public record UpdateReportScheduleRequest(
        String name,
        Boolean enabled,
        ScheduleFrequency frequency,
        PeriodOffsetAnchor periodOffsetAnchor,
        Integer periodOffsetDays,
        String outputFormat,
        List<UUID> datasetIds,
        List<UUID> chartTemplateIds
) {
}
