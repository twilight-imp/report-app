package com.diplom.report_backend.application.schedule.dto;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record UpdateReportScheduleCommand(
        @Size(max = 255) String name,
        Boolean enabled,
        ScheduleFrequency frequency,
        PeriodOffsetAnchor periodOffsetAnchor,
        Integer periodOffsetDays,
        ReportOutputFormat outputFormat,
        List<UUID> datasetIds,
        List<UUID> chartTemplateIds
) {
}
