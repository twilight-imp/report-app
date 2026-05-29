package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;

import java.util.Collections;
import java.util.List;

public final class ChartDataRefPointsParser {

    private ChartDataRefPointsParser() {
    }

    public static List<ChartDataPoint> singleSeriesPoints(Chart chart) {
        if (chart == null || chart.dataRef() == null) {
            return List.of();
        }
        return singleSeriesPoints(chart.dataRef());
    }

    public static List<ChartDataPoint> singleSeriesPoints(String dataRef) {
        List<ChartDataSeries> series = ChartDataRefCodec.parse(dataRef).series();
        if (series.isEmpty()) {
            return List.of();
        }
        if (series.size() > 1) {
            return List.of();
        }
        return Collections.unmodifiableList(series.get(0).points() == null ? List.of() : series.get(0).points());
    }

    public static List<List<ChartDataPoint>> multiSeriesPointLists(String dataRef) {
        List<ChartDataSeries> series = ChartDataRefCodec.parse(dataRef).series();
        if (series.size() <= 1) {
            return List.of();
        }
        return series.stream()
                .map(block -> Collections.unmodifiableList(block.points() == null ? List.of() : block.points()))
                .toList();
    }
}
