package com.diplom.report_backend.application.report.dto;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReportView(
        UUID id,
        String reportName,
        ReportOutputFormat outputFormat,
        String outputFormatRu,
        ReportStatus status,
        String statusRu,
        LocalDate periodFrom,
        LocalDate periodTo,
        String createdByDisplayName,
        List<UUID> datasetIds,
        List<UUID> chartTemplateIds,
        List<String> fileNames,
        boolean archived,
        Instant createdAt,
        Instant startedAt,
        Instant finishedAt,
        UUID scheduleId,
        String scheduleName,
        boolean scheduled
) {
}
