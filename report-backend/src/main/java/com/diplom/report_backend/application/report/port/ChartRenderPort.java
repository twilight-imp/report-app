package com.diplom.report_backend.application.report.port;

import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;

import java.time.LocalDate;

public interface ChartRenderPort {
    Chart render(Dataset dataset, ChartTemplate template, LocalDate periodFrom, LocalDate periodTo);
}
