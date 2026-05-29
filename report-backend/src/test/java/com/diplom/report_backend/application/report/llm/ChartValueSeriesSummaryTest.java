package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartValueSeriesSummaryTest {

    @Test
    void summaryUsesYOnlyAndIncludesAggregates() {
        List<ChartDataPoint> points = List.of(
                new ChartDataPoint("2024-01-01", "1"),
                new ChartDataPoint("2024-01-02", "2"),
                new ChartDataPoint("2024-01-03", "3"),
                new ChartDataPoint("2024-01-04", "4"),
                new ChartDataPoint("2024-01-05", "5"),
                new ChartDataPoint("2024-01-06", "6")
        );
        String s = ChartValueSeriesSummary.summarizeFromChartPoints(points);
        assertTrue(s.contains("n=6"));
        assertTrue(s.contains("min="));
        assertTrue(s.contains("max="));
        assertFalse(s.contains("2024"));
    }
}
