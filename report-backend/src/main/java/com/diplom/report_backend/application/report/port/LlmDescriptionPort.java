package com.diplom.report_backend.application.report.port;

import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import com.diplom.report_backend.domain.report.model.TextDescription;

import java.time.LocalDate;

public interface LlmDescriptionPort {
    TextDescription describe(
            ChartTemplate template,
            Chart chart,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber
    );

    TextDescription describe(
            ChartTemplate template,
            Chart chart,
            Dataset dataset,
            LocalDate periodFrom,
            LocalDate periodTo,
            int figureNumber,
            String periodComparisonHint
    );
}
