package com.diplom.report_backend.application.schedule.dto;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateReportScheduleCommand(
        @NotBlank String createdByExternalId,
        @NotBlank String createdByDisplayName,
        @NotBlank @Size(max = 255) String name,
        @NotNull ScheduleFrequency frequency,
        @NotNull PeriodOffsetAnchor periodOffsetAnchor,
        int periodOffsetDays,
        @NotNull ReportOutputFormat outputFormat,
        @NotEmpty List<UUID> datasetIds,
        @NotEmpty List<UUID> chartTemplateIds
) {
}
