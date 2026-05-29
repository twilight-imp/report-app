package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.domain.report.model.Chart;

import java.util.List;

public final class ChartSeriesTotals {

    private ChartSeriesTotals() {
    }

    public static double totalValue(Chart chart) {
        if (chart == null) {
            return 0d;
        }
        List<LlmCategorySlice> slices = LlmCategorySlicesResolver.resolve(chart);
        if (!slices.isEmpty()) {
            return slices.stream().mapToDouble(LlmCategorySlice::value).sum();
        }
        double sum = 0d;
        List<ChartDataPoint> single = ChartDataRefPointsParser.singleSeriesPoints(chart);
        for (ChartDataPoint point : single) {
            sum += yFromPoint(point.y());
        }
        if (sum > 0d || single.isEmpty()) {
            return sum;
        }
        List<List<ChartDataPoint>> multi = ChartDataRefPointsParser.multiSeriesPointLists(chart.dataRef());
        for (List<ChartDataPoint> series : multi) {
            for (ChartDataPoint point : series) {
                sum += yFromPoint(point.y());
            }
        }
        return sum;
    }

    private static double yFromPoint(String yRaw) {
        if (yRaw == null || yRaw.isBlank()) {
            return 0d;
        }
        try {
            return Double.parseDouble(yRaw.replace(',', '.'));
        } catch (NumberFormatException exception) {
            return 0d;
        }
    }
}
