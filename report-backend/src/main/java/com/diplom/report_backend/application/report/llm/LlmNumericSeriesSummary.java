package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.domain.report.model.Chart;

import java.util.List;

public final class LlmNumericSeriesSummary {

    private LlmNumericSeriesSummary() {
    }

    public static String forLlmPrompt(Chart chart) {
        if (chart == null) {
            return "";
        }
        List<ChartDataPoint> single = ChartDataRefPointsParser.singleSeriesPoints(chart);
        if (!single.isEmpty()) {
            if (!CategoricalAxisDetector.buildSlicesFromChartPoints(single).isEmpty()) {
                return "";
            }
            if (isShareChartType(chart.chartType())) {
                return "";
            }
            return ChartValueSeriesSummary.summarizeFromChartPoints(single);
        }
        List<List<ChartDataPoint>> multi = ChartDataRefPointsParser.multiSeriesPointLists(chart.dataRef());
        if (multi.isEmpty()) {
            return "";
        }
        List<String> perSeries = multi.stream()
                .map(ChartValueSeriesSummary::summarizeFromChartPoints)
                .toList();
        return ChartValueSeriesSummary.combineNumberedSeriesStrictOrder(perSeries);
    }

    private static boolean isShareChartType(String chartType) {
        if (chartType == null || chartType.isBlank()) {
            return false;
        }
        String normalized = chartType.trim().toUpperCase();
        return "DONUT".equals(normalized) || "PIE".equals(normalized);
    }
}
