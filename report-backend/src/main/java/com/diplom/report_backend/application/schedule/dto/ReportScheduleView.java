package com.diplom.report_backend.application.schedule.dto;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReportScheduleView(
        UUID id,
        String name,
        boolean enabled,
        boolean archived,
        ScheduleFrequency frequency,
        String frequencyRu,
        int periodOffsetDays,
        PeriodOffsetAnchor periodOffsetAnchor,
        String periodOffsetDescriptionRu,
        ReportOutputFormat outputFormat,
        String outputFormatRu,
        List<UUID> datasetIds,
        List<String> datasetNames,
        List<UUID> chartTemplateIds,
        List<String> chartTemplateNames,
        String createdByExternalId,
        String createdByDisplayName,
        Instant lastRunAt,
        Instant nextRunAt,
        Instant createdAt,
        Instant updatedAt
) {
}
