package com.diplom.report_backend.application.report.chart;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonthlySeriesNormalizerTest {

    @Test
    void fillsMissingFebruaryWithZero() {
        List<ChartDataPoint> points = List.of(
                new ChartDataPoint("2025-01", "10"),
                new ChartDataPoint("2025-03", "20"));
        List<ChartDataPoint> filled = MonthlySeriesNormalizer.fillMissingMonths(
                points,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 3, 31));

        assertEquals(3, filled.size());
        assertTrue(filled.get(0).x().contains("янв"));
        assertTrue(filled.get(1).x().contains("фев"));
        assertTrue(filled.get(2).x().contains("мар"));
        assertEquals("0", filled.get(1).y());
    }
}
