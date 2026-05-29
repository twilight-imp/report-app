package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportChartDataInspectorTest {

    @Test
    void detectsEmptySingleSeries() {
        Chart chart = chart("LINE", ChartDataRefCodec.serialize("schema.table", List.of(
                new ChartDataSeries("Y", List.of()))));
        assertFalse(ReportChartDataInspector.hasRenderableData(chart));
    }

    @Test
    void detectsNonEmptySingleSeries() {
        Chart chart = chart("LINE", ChartDataRefCodec.serialize("schema.table", List.of(
                new ChartDataSeries("Y", List.of(new ChartDataPoint("2025-01", "10"))))));
        assertTrue(ReportChartDataInspector.hasRenderableData(chart));
    }

    @Test
    void detectsNonEmptyMultiSeries() {
        Chart chart = chart("LINE", ChartDataRefCodec.serialize("schema.table", List.of(
                new ChartDataSeries("revenue", List.of(new ChartDataPoint("2025-01", "1"))),
                new ChartDataSeries("cost", List.of()))));
        assertTrue(ReportChartDataInspector.hasRenderableData(chart));
    }

    private static Chart chart(String chartType, String dataRef) {
        return new Chart(UUID.randomUUID(), "Диаграмма", chartType, dataRef);
    }
}
