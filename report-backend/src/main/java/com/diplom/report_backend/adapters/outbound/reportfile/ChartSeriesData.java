package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;

import java.util.ArrayList;
import java.util.List;

public record ChartSeriesData(String name, List<String> xLabels, List<Double> yValues) {

    public static List<ChartSeriesData> parse(String dataRef) {
        List<ChartSeriesData> result = new ArrayList<>();
        for (ChartDataSeries series : ChartDataRefCodec.parse(dataRef).series()) {
            result.add(parseSeries(series));
        }
        if (result.isEmpty()) {
            result.add(new ChartSeriesData("Y", List.of("N/A"), List.of(0d)));
        }
        return result;
    }

    private static ChartSeriesData parseSeries(ChartDataSeries series) {
        List<String> xLabels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        List<ChartDataPoint> points = series.points() == null ? List.of() : series.points();
        for (ChartDataPoint point : points) {
            if (point.x() == null || point.y() == null) {
                continue;
            }
            xLabels.add(point.x());
            values.add(ReportContentUtils.parseDouble(point.y()));
        }
        if (xLabels.isEmpty()) {
            xLabels.add("N/A");
            values.add(0d);
        }
        String name = series.name() == null || series.name().isBlank() ? "Y" : series.name();
        return new ChartSeriesData(name, xLabels, values);
    }
}
