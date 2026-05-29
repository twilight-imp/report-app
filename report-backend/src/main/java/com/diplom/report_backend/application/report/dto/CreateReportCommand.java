package com.diplom.report_backend.application.report.dto;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateReportCommand(
        @NotBlank String createdByExternalId,
        @NotBlank String createdByDisplayName,
        @NotBlank String reportName,
        @NotNull ReportOutputFormat outputFormat,
        @NotNull LocalDate periodFrom,
        @NotNull LocalDate periodTo,
        @NotEmpty List<UUID> datasetIds,
        @NotEmpty List<UUID> chartTemplateIds,
        UUID scheduleId
) {
    public CreateReportCommand(
            String createdByExternalId,
            String createdByDisplayName,
            String reportName,
            ReportOutputFormat outputFormat,
            LocalDate periodFrom,
            LocalDate periodTo,
            List<UUID> datasetIds,
            List<UUID> chartTemplateIds
    ) {
        this(
                createdByExternalId,
                createdByDisplayName,
                reportName,
                outputFormat,
                periodFrom,
                periodTo,
                datasetIds,
                chartTemplateIds,
                null
        );
    }
}
