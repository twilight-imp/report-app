package com.diplom.report_backend.application.report.port;

import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;

import java.util.List;
import java.util.UUID;

public interface ReferenceDataPort {
    List<Dataset> findDatasetsByIds(List<UUID> ids);
    List<ChartTemplate> findReportTemplatesByIds(List<UUID> ids);
}
