package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.domain.report.model.Chart;

import java.util.List;

public final class LlmCategorySlicesResolver {

    private LlmCategorySlicesResolver() {
    }

    public static List<LlmCategorySlice> resolve(Chart chart) {
        return CategoricalAxisDetector.buildSlicesFromChartPoints(
                ChartDataRefPointsParser.singleSeriesPoints(chart));
    }
}
