package com.diplom.report_backend.domain.report.service;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;

import java.util.List;

public class ReportGenerationDomainService {

    public Dataset findDatasetForTemplate(List<Dataset> datasets, ChartTemplate template) {
        return datasets.stream()
                .filter(item -> item.id().equals(template.datasetId()))
                .findFirst()
                .orElseThrow(() -> new ReportDomainException("Template dataset mismatch"));
    }

    public Chart findChartForTemplate(List<Chart> charts, ChartTemplate template) {
        return charts.stream()
                .filter(item -> item.templateId().equals(template.id()))
                .findFirst()
                .orElseThrow(() -> new ReportDomainException("Missing chart for template"));
    }
}


