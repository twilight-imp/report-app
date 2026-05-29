package com.diplom.report_backend.domain.report.model;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReportAggregate(
        UUID id,
        String reportName,
        ReportOutputFormat outputFormat,
        LocalDate periodFrom,
        LocalDate periodTo,
        ReportStatus status,
        List<Dataset> datasets,
        List<ChartTemplate> templates,
        List<Chart> charts,
        List<TextDescription> descriptions
) {
    public ReportAggregate withGeneratedContent(List<Chart> newCharts, List<TextDescription> newDescriptions) {
        return new ReportAggregate(id, reportName, outputFormat, periodFrom, periodTo, status, datasets, templates, newCharts, newDescriptions);
    }
}
