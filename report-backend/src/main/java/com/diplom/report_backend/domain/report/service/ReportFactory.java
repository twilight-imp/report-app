package com.diplom.report_backend.domain.report.service;

import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ReportFactory {
    public Report createDraft(String reportName, ReportOutputFormat outputFormat, LocalDate periodFrom,
            LocalDate periodTo, String createdByDisplayName, List<UUID> datasetIds, List<UUID> chartTemplateIds) {
        Report report = new Report(
                UUID.randomUUID(),
                reportName,
                outputFormat == null ? ReportOutputFormat.PDF : outputFormat,
                periodFrom,
                periodTo,
                createdByDisplayName == null ? null : createdByDisplayName.trim(),
                datasetIds,
                chartTemplateIds,
                List.of(),
                false,
                ReportStatus.CREATED,
                Instant.now(),
                null,
                null
        );
        report.validateForCreation();
        return report;
    }
}


