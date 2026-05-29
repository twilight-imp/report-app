package com.diplom.report_backend.adapters.inbound.rest.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CreateReportRequest(

        String createdByExternalId,
        String createdByDisplayName,
        @NotBlank String reportName,
        String outputFormat,
        @NotNull LocalDate periodFrom,
        @NotNull LocalDate periodTo,
        @NotEmpty List<UUID> datasetIds,
        @NotEmpty List<UUID> chartTemplateIds
) {
}
